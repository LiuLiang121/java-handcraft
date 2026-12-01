# D1 集合源码

## ArrayList
- 无参构造后数组长度是 0（不是 10），第一次 add 才变 10
- 扩容 1.5 倍：`oldCapacity + (oldCapacity >> 1)`，实测路径 10→15→22→33→49
- get 必须按 size 检查，不能按 elementData.length，否则 get(45) 返回 null

## HashMap
- new 之后 table 是 null，第一次 put 才 `new Node[16]`
- 20 个冲突 key 实测：16→32→64
- 第 9、10 次触发 treeifyBin，但数组 <64 只扩容不树化
- 第 11 次才变 `TreeNode`（红黑树）
- 扩容拆分用 `(e.hash & oldCap) == 0`，免去重算 hash

## 今日踩坑
- `java`/`javac` 指向 Oracle javapath 的坏跳板（退出码 0xC0000409），必须用 `D:\jdk\bin\` 下的全路径