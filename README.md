# java-handcraft

手写 JDK 核心组件的练习仓库：不看答案，从源码出发自己实现一遍，再用实验验证结论。

目的不是造轮子，是把「面试常问的底层原理」变成「我亲手写过的代码」。

## 内容

| 组件 / 实验 | 说明 | 位置 |
|---|---|---|
| `MyArrayList` | 手写动态数组：1.5 倍扩容、`System.arraycopy` 搬数据、按 `size` 做越界检查 | `src/MyArrayList.java` |
| `HashMapDemo` | 用 20 个 `hashCode` 相同的 key 观察扩容与树化：16 → 32 → 64，第 11 次才转 `TreeNode` | `src/HashMapDemo.java` |
| 源码笔记 | 逐行读 `ArrayList` / `HashMap` 的结论与踩坑 | `notes/` |

## 关键结论（自己跑出来的）

- `new ArrayList<>()` 之后数组长度是 **0**，第一次 `add` 才变成 10
- 扩容是 `oldCapacity + (oldCapacity >> 1)`，即 1.5 倍向下取整：10 → 15 → 22 → 33 → 49
- `get` 必须按 `size` 检查越界，按 `elementData.length` 会让 `get(45)` 静默返回 `null`
- `new HashMap<>()` 之后 `table` 是 **null**，第一次 `put` 才 `new Node[16]`
- 链表到 8 触发 `treeifyBin`，但**数组长度 < 64 时只扩容不树化**
- 扩容拆分链表用 `(e.hash & oldCap) == 0`，留原位或挪 `j + oldCap`，**不用重算 hash**

## 运行

```bash
# 编译（JDK 21）
javac -encoding UTF-8 -d out src/MyArrayListDemo.java
javac -encoding UTF-8 -d out src/HashMapDemo.java

# 运行
java -cp out MyArrayListDemo
java --add-opens java.base/java.util=ALL-UNNAMED -cp out HashMapDemo
```

> `HashMapDemo` 用反射读取 `HashMap.table` 观察内部结构，JDK 9+ 需要 `--add-opens` 才能访问。

## 环境

- JDK 21
- IntelliJ IDEA 2024.2
- Windows 11

## 笔记

- [D1 集合源码](notes/day1-arraylist.md)
