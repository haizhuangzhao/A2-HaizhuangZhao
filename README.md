# A2 - Theme Park Attraction & Visitor Management System

PROG2004 Object Oriented Programming - Assessment 2

## 项目结构

```
src/
├── AssignmentTwo.java   # 主方法,分 8 个逻辑段落演示全部功能
├── Person.java          # 抽象基类:人员(ID/姓名/年龄)
├── Staff.java           # 员工
├── Visitor.java         # 访客(Comparable 按年龄排序)
├── Inspectable.java     # 可检查接口(检查/关闭/重开/记录结果)
├── Attraction.java      # 抽象基类:景点共享状态与行为
├── Ride.java            # 游乐设施
├── Show.java            # 演出
├── Toilet.java          # 厕所(可检查但不是景点)
├── Park.java            # 公园管理(HashMap 查找 + HashSet 去重)
└── ParkIO.java          # 备份/恢复(CSV 文件 + 容错)
```

## 设计决策说明

### 四大面向对象支柱在代码中的体现

| 支柱 | 位置 | 为什么 |
|------|------|--------|
| **封装 Encapsulation** | `Person`/`Attraction` 的字段全部 `private final`,通过带校验的构造器和只读 getter 访问 | 外部代码能读但不能把对象置于非法状态(如负数年龄、空 ID) |
| **继承 Inheritance** | `Person → Staff/Visitor`,`Attraction → Ride/Show` | 共享状态(队列、历史、周期计数)只写一次,子类只提供差异 |
| **多态 Polymorphism** | `Attraction` 抽象方法 `canRunCycle()`,Ride 与 Show 各自实现 | 共享运行机制,但"是否可运行"的规则各自不同 |
| **抽象 Abstraction** | `Attraction`、`Person` 为 `abstract`;`Inspectable` 为接口 | 阻止创建"通用景点/通用人",用契约连接无关类型 |

### 集合的选择

- **`ArrayDeque`(队列)** — 等待队列。FIFO 先进先出,无固定上限,精确匹配"按到达顺序服务"。
- **`ArrayList`** — 访问历史。允许同一访客多次出现(多次乘坐),需要顺序遍历和排序。
- **`HashMap`** — `Park` 按 ID 存景点,O(1) 直接查找,不用遍历。
- **`HashSet`** — 统计全天去重访客数,同一访客(按 ID 相等)只算一次。

### `equals`/`hashCode`/`compareTo` 的设计

`Visitor` 按 **ID** 定义相等(`equals`/`hashCode`),这样 `HashSet`/`contains` 能识别"同一个访客";同时实现 `Comparable<Visitor>` 按**年龄**排序,满足 Part 1/4 的年龄排序需求。姓名+年龄的第二种排序用独立的 `Comparator` 实现,与年龄排序互不干扰。

### 文件 I/O 的容错(Part 7)

- 单文件 CSV,一行一条记录,逗号分隔,分 `ATTR/OP/WAIT/HIST` 四类记录。
- `try-with-resources` 保证文件始终关闭。
- 缺失文件、损坏行(数字格式错、非法 ID 等)被**捕获并跳过**,不让一行坏数据毁掉整个公园,通过 `IllegalArgumentException` 统一兜底。

### 并发(Part 8)

- `ExecutorService`(固定线程池)+ `submit(Runnable)` 并发运行,`awaitTermination` 等待全部完成。
- 公园总服务数用 `AtomicInteger` 原子递增,保证多线程同时更新时计数正确。
- 两个 attraction 各跑 3 个 cycle,最终合计 10 名访客被服务,验证了并发正确性。

## 运行方式

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out AssignmentTwo
```

## 提交清单

- [ ] 重命名项目为 `A2-<你的MySCU用户名>`
- [ ] 用 WakaTime 追踪编码时间
- [ ] 定期 commit 到 GitHub(每次附清晰说明)
- [ ] 录制 ≤5 分钟视频,讲解四大支柱 + 集合选型,上传 SCU OneDrive
