# D4 MySQL 索引与事务

> 2026-12-04　当天完成：建库建表 + 造 1 万行 + 4 条 EXPLAIN 实测 + 覆盖索引对比
> 完整教程见 `mysql-basics\索引与事务零基础.md`，本文是我自己的整理版。

---

## 1. 今天做了什么

1. 建 `user_center` 库，3 张表：`user` / `role` / `user_role`
2. `user` 表造 **10000 行**数据（笛卡尔积技巧）
3. 用 `EXPLAIN` 验证索引**生效**和**失效**各两条
4. 对比 `SELECT name` 和 `SELECT *`，亲眼看到 `Using index`（覆盖索引）和回表
5. 事务隔离实验（RC / RR 两个窗口）—— 见第 7 节

---

## 2. 表结构与造数技巧

```sql
CREATE TABLE `user` (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    name       VARCHAR(50)  NOT NULL,
    age        INT          NOT NULL,
    email      VARCHAR(100),
    created_at DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_email (email),
    KEY idx_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
```

**造 1 万行不用写 1 万条 insert**：

```sql
-- 建一个装 0~9 的小表，自己和自己笛卡尔积 4 次：10×10×10×10 = 10000
CREATE TABLE nums (n INT);
INSERT INTO nums VALUES (0),(1),(2),(3),(4),(5),(6),(7),(8),(9);

INSERT INTO `user` (name, age, email)
SELECT CONCAT('张', k), 18 + (k % 40), CONCAT('u', k, '@test.com')
FROM (SELECT a.n + b.n*10 + c.n*100 + d.n*1000 + 1 AS k
      FROM nums a CROSS JOIN nums b CROSS JOIN nums c CROSS JOIN nums d) t;
```

**记住这个思路**：造大量测试数据时，用「小表自连接」代替循环，比写 1 万条 SQL 快得多。

---

## 3. 索引原理速记

### 为什么是 B+ 树

| 结构 | 为什么不行 |
|---|---|
| 哈希 | 只能等值查询，不支持范围和排序 |
| 二叉树/红黑树 | 树太高，100 万行约 20 层 = 20 次磁盘 IO |
| B 树 | 每个节点都存数据，能放的 key 少，树还是高 |

**B+ 树三个优势**：
1. **矮胖**：非叶子只存 key，一个 16KB 页放几百个 key，3~4 层撑千万级
2. **范围快**：数据全在叶子，叶子之间有**双向链表**
3. **稳定**：所有查询都走到叶子，高度一致

### 聚簇索引 vs 二级索引

| | 聚簇索引（主键） | 二级索引（普通索引） |
|---|---|---|
| 叶子存什么 | **整行数据** | 索引列 + **主键值** |
| 数量 | 1 个 | 多个 |
| 查询代价 | 直接拿到 | 拿主键**回表**再查一次 |

所以：**主键要短、要自增**（随机主键会导致页分裂）。

---

## 4. EXPLAIN 实测（真实结果）

```sql
USE user_center;
EXPLAIN SELECT * FROM user WHERE name = '张500';
EXPLAIN SELECT * FROM user WHERE name LIKE '张5%';
EXPLAIN SELECT * FROM user WHERE name LIKE '%张5%';
EXPLAIN SELECT * FROM user WHERE age = 30;
EXPLAIN SELECT name FROM user WHERE name = '张500';
EXPLAIN SELECT * FROM user WHERE name = '张500';
```

| SQL | type | key | rows | Extra | 结论 |
|---|---|---|---|---|---|
| `name = '张500'` | `ref` | `idx_name` | **1** | NULL | ✅ 命中，回表 |
| `name LIKE '张5%'` | `range` | `idx_name` | 1111 | Using index condition | ✅ 范围扫描 |
| `name LIKE '%张5%'` | `ALL` | NULL | **9978** | Using where | ❌ 全表扫 |
| `age = 30` | `ALL` | NULL | 9978 | Using where | ❌ 没索引 |
| `SELECT name` | `ref` | `idx_name` | 1 | **Using index** | ✅ 覆盖索引 |
| `SELECT *` | `ref` | `idx_name` | 1 | NULL | 回表 |

**判断标准**：`type = ALL` 或 `key = NULL` → 索引没生效。

### 三个值得记的细节

**① `rows = 9978` 不是 10000**
`EXPLAIN` 的 `rows` 是**估算值**（InnoDB 采样统计），不是实际扫描行数。想要真实值用 `EXPLAIN ANALYZE`（8.0.18+）。

**② `key_len = 202` 怎么来的**
`name VARCHAR(50)` + utf8mb4 → `50 × 4 = 200`，再加 varchar 的 2 字节长度前缀 = **202**。
**用途**：判断联合索引用到了几列。`key_len` 变大 = 多用到一列。

**③ `Using index condition` 是索引下推（ICP）**
MySQL 5.6+：把 where 条件下推到存储引擎层，先在索引里过滤，再决定要不要回表 → 减少回表次数。

**④ `Using index` 是覆盖索引**
查询的列全在索引里，不需要回表。`SELECT *` 必然破坏覆盖索引 → 这是"避免 select *"的硬理由。

---

## 5. 索引失效的 6 个场景

| # | 场景 | 例子 | 原因 |
|---|---|---|---|
| 1 | 对索引列做**函数/运算** | `WHERE YEAR(created_at)=2026` | 树里存的是原值 |
| 2 | **隐式类型转换** | `WHERE phone = 13800138000`（phone 是 varchar） | 相当于对列做了 CAST |
| 3 | **前导模糊** | `WHERE name LIKE '%张'` | 不知道开头，没法从根走 |
| 4 | **联合索引跳过最左列** | 索引 `(a,b)` 却 `WHERE b=2` | 树按 a 排序，b 是乱序的 |
| 5 | **OR 连了无索引列** | `WHERE name='x' OR age=20` | 两边都要扫 |
| 6 | **区分度太低** | `WHERE gender='男'` | 优化器判断不如全表扫 |

**最隐蔽的是第 2 条**：`varchar` 列写数字不报错，但索引直接失效。

---

## 6. 事务：ACID 与隔离级别

| 特性 | 靠什么实现 |
|---|---|
| 原子性 A | **undo log** |
| 一致性 C | 由 A/I/D 共同保证 |
| 隔离性 I | **锁 + MVCC** |
| 持久性 D | **redo log** |

| 隔离级别 | 脏读 | 不可重复读 | 幻读 |
|---|---|---|---|
| 读未提交 RU | 会 | 会 | 会 |
| 读已提交 RC | 防住 | 会 | 会 |
| **可重复读 RR（默认）** | 防住 | 防住 | 基本防住（间隙锁） |
| 串行化 | 防住 | 防住 | 防住 |

**三种现象**：
- **脏读**：读到别人**没提交**的数据
- **不可重复读**：同一事务两次读，**值变了**（update）
- **幻读**：同一事务两次读，**行数变了**（insert/delete）

---

## 7. MVCC 与我的实验记录

**三个组件**：
1. 隐藏字段 `trx_id`（谁改的）、`roll_pointer`（指向旧版本）
2. **undo log 版本链**：一行数据保留多个历史版本
3. **ReadView**：读时生成快照，只挑快照内已提交的版本

**RR 与 RC 的唯一区别**：

| | ReadView 生成时机 |
|---|---|
| **RR** | 事务第一次 SELECT 时生成，**整个事务复用** → 可重复读 |
| **RC** | **每次 SELECT 都重新生成** → 能读到新提交的数据 |

### 实验记录

**RC（读已提交）**

| 时刻 | 会话 A | 会话 B |
|---|---|---|
| 1 | `START TRANSACTION;` `SELECT age FROM user WHERE id=1;` → **48** | |
| 2 | | `UPDATE user SET age=99 WHERE id=1;` `COMMIT;` |
| 3 | `SELECT age FROM user WHERE id=1;` → **99** | |

结论：**变了 → 不可重复读**。RC 下每次 SELECT 都新建 ReadView。

**RR（可重复读）**

| 时刻 | 会话 A | 会话 B |
|---|---|---|
| 1 | `START TRANSACTION;` `SELECT age FROM user WHERE id=1;` → **20** | |
| 2 | | `UPDATE user SET age=88 WHERE id=1;` `COMMIT;` |
| 3 | `SELECT age FROM user WHERE id=1;` → **20** | |

结论：**没变 → 可重复读**。RR 下第一次 SELECT 生成 ReadView，整个事务复用。

**快照读 vs 当前读**（同一个事务内）

- `SELECT age FROM user WHERE id=1;` → 20（快照读，走 MVCC 历史版本）
- `SELECT age FROM user WHERE id=1 FOR UPDATE;` → 88（当前读，读最新已提交值并加锁）
### 间隙锁

```sql
-- 会话 A
SELECT * FROM user WHERE id BETWEEN 100 AND 200 FOR UPDATE;
-- 会话 B（卡住 = 间隙锁生效）
INSERT INTO user (id, name, age, email) VALUES (150, '插队的', 30, 'gap@test.com');
```

**间隙锁锁的是行与行之间的空隙**，防止别的事务插入造成幻读。只在 RR 生效，只防插入不防修改，范围过大容易死锁。

---

## 8. 我踩的坑

1. **在 PowerShell 里输 SQL**：`mysql -e "..."` 执行完就退回 PowerShell 了，后面输 SQL 全报错（`--` 被当成减减运算符）。**看到 `mysql>` 才能输 SQL。**
2. `MySQL80` 服务默认是**手动启动**，开机后不启动，连不上报 10061。
3. `EXPLAIN` 的 `rows` 是估算值，别当成真实扫描行数。

---

## 9. 待补

- [ ] 联合索引 `(name, age)` 的 `key_len` 对比（202 → 207）
- [ ] 慢查询日志怎么开（`slow_query_log`）
