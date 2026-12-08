# Android 复习错题本

> 记录每轮问答中答错、答偏或没答上来的知识点。格式：题目 → 我的答案 → 正确理解 → 一句话记牢。
> 最近更新：2026-12-04

## 一、XML 与布局

### 1. ImageView 的 scaleType 默认值 —— 答错 
- 我的答案：没设 scaleType 时，效果算 centerCrop。
- 正确理解：不写 `scaleType` 时默认是 **fitCenter**，不是 centerCrop。
  - `fitCenter`（默认）：等比缩放，完整显示整张图，多出来的地方留白，不裁剪。
  - `centerCrop`：等比放大到填满控件，超出部分裁掉。
  - `fitXY`：不管比例直接拉伸填满，会变形。
- 一句话记牢：不写 scaleType = fitCenter = 完整显示、可能留白。

### 2. android:foreground 是什么 —— 只答出 background
- 我的答案：不知道 foreground 是干什么的。
- 正确理解：`background` 画在控件背后；`foreground` 画在内容之上，是一层前景。
  - 典型用途：点击水波纹 `?attr/selectableItemBackground`、半透明遮罩表示禁用或选中。
  - `FrameLayout` 一直支持，其他 ViewGroup 从 API 23 起支持。
- 一句话记牢：background 在背后，foreground 盖在内容上面。

### 3. style 和 theme 的区别 —— 答偏
- 我的答案：style 是字体风格（斜体、加粗）；theme 不太了解。
- 正确理解：
  - `style` 是"一组属性的打包"，给单个控件复用，布局里写 `style="@style/Xxx"`，颜色、边距、背景都能放。
  - 斜体、加粗是 `android:textStyle="bold|italic"` 这个属性，不是 style 这个概念。
  - `theme` 是"整个 App 或 Activity 的属性集合"，在 `themes.xml` 定义、在 Manifest 的 `android:theme` 挂载。
  - 改 `colorPrimary` 全局变色，是因为 Material 控件默认都从主题取色。
- 一句话记牢：style 管一个控件，theme 管一片控件。

### 4. ConstraintLayout 的 0dp —— 基本答对，需补细节
- 我的答案：宽交给约束布局决定，不写死。
- 正确理解：`0dp` 叫 `match_constraint`（代码里 `MATCH_CONSTRAINT`），宽度由约束决定；必须左右都有约束，只约束左边宽度可能变成 0。
  - 和 `LinearLayout` 的 `0dp + layout_weight`（按比例分剩余空间）不是一回事。
- 一句话记牢：Constraint 的 0dp 靠约束撑开，Linear 的 0dp 靠 weight 分配。

## 二、Activity 与生命周期

### 5. onSaveInstanceState 能不能代替 SharedPreferences —— 答对
- 我的答案：临时保存 UI 状态和输入内容，存在内存里，不能做持久化。
- 补充要点：
  - 只在系统要重建 Activity 时调用（转屏、切深色模式、内存不足回收）；用户主动按返回键退出不调用。
  - 存在 Bundle 里，大小约 1MB，存大对象会抛 `TransactionTooLargeException`。
  - SP 写到文件，App 重启还在；Bundle 只在这一次重建里有效。
- 一句话记牢：SP 是关掉再打开还在，Bundle 是这次重建还在。

## 三、数据层

### 6. 错题表的去重粒度 —— 已核实，口述记错
- 正确现状（2026-12-07 查 `MistakeRecord.kt` 确认）：唯一索引是 `chapter_id + left_num + right_num + symbol + empty_position`，**不含 `level_id`**。
  - 同一道题跨关卡错只留一条，`mistakeCount` 累加，这个设计是对的。
- 真正的问题：`MistakeQuestionServiceImpl` 更新时执行 `old.copy(mistakeCount + 1, lastMistakeTime = now)`，`levelId` 沿用旧值，所以它表示"**首次**错误所在关卡"，不是"最近一次"。
  - 想让 `levelId` 表示最近一次，update 时要一并写新的 `levelId`。
- 答辩说法：错题按"同章节同算式同挖空"去重，`levelId` 记录首次错误关卡。
- 备注：此前按用户口述记的"索引含 levelId、跨关卡存两条"是错的，已作废。

## 四、RecyclerView

### 7. ViewHolder 的作用 —— 答偏
- 我的答案：把 View 传进去、返回自定义布局的 View 对象，不太清楚为什么要有这一层。
- 正确理解：ViewHolder 包住 item 的根 View，核心价值是缓存子控件的引用；`findViewById` 只在创建时做一次，绑定数据时直接拿现成引用。
  - 不做缓存的话，`onBindViewHolder` 每次滑动都要递归遍历 View 树找 id，会掉帧。
- 一句话记牢：ViewHolder 是"控件引用的缓存盒"。

### 8. notifyDataSetChanged 和 notifyItemChanged —— 不知道
- 正确理解：
  - `notifyDataSetChanged()`：全量刷新，所有可见 item 重新绑定，没有动画，丢失位置信息，性能差。
  - `notifyItemChanged(position)`：只刷新指定位置，有动画，性能好。
  - 增删要用 `notifyItemInserted` / `notifyItemRemoved`，否则列表长度对不上。
- 一句话记牢：能精准刷新就别全量刷。

### 9. LayoutManager 的作用 —— 不知道
- 正确理解：LayoutManager 负责测量和摆放 item。`LinearLayoutManager` 排成一条（竖或横），`GridLayoutManager` 排成网格。
  - 分工：Adapter 提供数据和 View，LayoutManager 决定摆在哪。
- 一句话记牢：Adapter 管内容，LayoutManager 管排布。

### 10. Adapter 三个方法的调用频率 —— 答对但漏了关键
- 我的答案：分别负责数量、创建 ViewHolder、绑定数据。
- 补充要点：`onCreateViewHolder` 只在需要新 holder 时调用（约等于屏幕可见个数加缓存）；`onBindViewHolder` 每次 item 滑入可见区域都会调用。
- 一句话记牢：创建一次，绑定多次。

## 五、事件与回调

### 11. 什么是匿名内部类 —— 不熟悉
- 定义：没有类名、在使用的地方现场定义的一次性类。Java 里形如 `new View.OnClickListener() { ... }`，Kotlin 里是 `object : View.OnClickListener { ... }`。
- 为什么需要：接口不能直接 `new`，必须有实现类；这个实现只用一次，单独建文件太啰嗦，就现场匿名写。
- 和 lambda 的关系：接口里只有一个抽象方法时可以简写成 `{ }`；有两个以上方法就必须写完整的 `object :`。
- 一句话记牢：匿名内部类 = 现场定义、没有名字、只用一次的接口实现。

### 12. onLongClick 的返回值 —— 基本答对，术语需修正
- 我的答案：true 表示已完成长按效果，false 表示还要进入下一步逻辑。
- 正确理解：返回 `true` 表示事件已被消费，后续的 `onClick` 不会再触发；返回 `false` 表示未消费，事件继续向外传递（可能走到点击逻辑或父容器）。
- 一句话记牢：true 是"到此为止"，false 是"继续往下传"。

### 13. 修正说明 —— 第 3 题问错了
- 原问题"匿名内部类为什么只能用 val / final"只适用于 Java：Java 要求外部局部变量是 final 或事实上的 final，因为局部变量在栈上、方法结束就销毁，而匿名对象可能活得更久，只能拷值进去。
- Kotlin 没有这个限制，`var` 也能被捕获，编译器会自动包一层。该项目是 Kotlin，本题作废。

## 六、少见但常考的布局属性

### 14. clipChildren 和 clipToPadding —— 半对
- 我的答案：clipChildren 控制子控件是否被父容器裁剪，不写不知道后果；clipToPadding 说反了。
- 正确理解：
  - `clipChildren` 默认 `true`：子 View 超出父边界会被裁掉。写 `false` 才能让放大、上浮、超出卡片的动画画出去（连击动画就靠它）。
  - `clipToPadding` 默认 `true`：内容不能画进 padding 区域。设 `false` 后内容能滑进 padding 里，常配合 `RecyclerView` 的 `paddingTop` 做"首项留白、滑动时可穿过"的效果。
- 一句话记牢：clipChildren 管子控件出界，clipToPadding 管内容进 padding。

### 15. includeFontPadding —— 不知道
- 正确理解：TextView 默认按字体的 ascent/descent 在文字上下留额外空间，中文看起来上下都不贴边。设 `includeFontPadding="false"` 去掉这层留白，垂直居中更准、控件更紧凑。
- 一句话记牢：觉得中文文字"悬在中间"，先试这一行。

### 16. overScrollMode 和 nestedScrollingEnabled —— 答偏（以为是标题栏）
- 正确理解：
  - `overScrollMode="never"`：关掉滚到边界时的拉伸回弹 / 边缘发光效果，游戏界面用它是防止滑动时画面抖动。
  - `nestedScrollingEnabled="false"`：让这个列表不参与嵌套滚动。放在 ScrollView 里的 RecyclerView 常关掉，避免内外两层抢手势导致卡顿。
- 一句话记牢：一个关"回弹光晕"，一个关"内外层抢滚动"。

### 17. app:srcCompat 和 android:src —— 答错（误以为 srcCompat 是展示方式）
- 我的答案：srcCompat 设置图片展示方式，src 是图片路径。
- 正确理解：`src` 是原生图片来源属性；`app:srcCompat` 是 AppCompat 提供、用于兼容 VectorDrawable 的属性，低版本系统靠它显示矢量图，并支持 `app:tint` 改色。
  - 展示方式（缩放、裁剪）是 `scaleType`，和这两个属性无关。
  - 项目里两种混用多半来自不同模板，建议统一写成 `app:srcCompat`。
- 一句话记牢：srcCompat 解决的是"矢量图兼容"，不是"怎么显示"。

## 七、ConstraintLayout 与资源属性

### 18. layout_constraintWidth_percent —— 不知道
- 正确理解：宽度占**父容器宽度**的百分比，取值 0~1，如 `0.6` 表示 60%。
  - 前提：`layout_width` 必须是 `0dp`（match_constraint）；写 `wrap_content` 完全不生效。
- 一句话记牢：百分比宽度只认 0dp，和 wrap_content 冲突。

### 19. layout_constraintDimensionRatio —— 半对
- 我的答案：设置宽高比，搭配宽高都写 0dp。
- 补充修正：`"16:9"` 是宽:高 = 16:9，`"1:1"` 是正方形；只要宽或高**至少一个是 0dp** 就生效，常见写法是宽 0dp、高 wrap_content。两个都写死数值时该属性无意义。
- 一句话记牢：比例要生效，必须有一边交给约束算。

### 20. chain 和 chainStyle —— 半对
- 我的答案：水平链，设置在链头，三种排布不知道。
- 正确理解：链（chain）是一串互相约束的控件，`chainStyle` 写在链头控件上。
  - `spread`（默认）：均匀铺开占满整行，两端贴边。
  - `spread_inside`：首尾贴边，中间空隙均分。
  - `packed`：全部挤在一起，整体位置由 `bias` 控制。
- 一句话记牢：spread 铺满、spread_inside 首尾贴边、packed 抱团。

### 21. android:fontFamily 和自定义字体 —— 半对
- 我的答案：字体库，后面加字体资源路径。
- 正确理解：字体文件放 `res/font/` 下，引用写 `android:fontFamily="@font/font_num"`，不能直接写 `font_num.ttf`。
  - `fontFamily` 也可以写系统字体名：`sans-serif`、`serif`、`monospace`，不用放文件。
- 一句话记牢：自定义字体用 `@font/名字`，写文件名无效。

## 八、控件级属性

### 22. focusable 和 clickable —— 半对
- 我的答案：控制能否聚焦、能否点击，加在 TextView 上就能点，比 Button 灵活。
- 补充要点：
  - `focusable`：能否被键盘 / 遥控 / 方向键选中；`clickable`：能否响应点击。TextView 默认两者都不行。
  - 容器写 `focusable="false"` 常是为了不抢子控件焦点；按钮写它是避免"第一次点击只选中、不触发点击"。
- 一句话记牢：focusable 管"选中"，clickable 管"点下去"。

### 23. maxLines 不配 ellipsize —— 不知道
- 正确理解：只写 `maxLines="1"`，超出部分被硬切掉，不会出现省略号，还可能切出半个字。
  - 要省略号必须加 `android:ellipsize="end"`（还有 start / middle / marquee）。
  - 宽度必须是有限值，`wrap_content` 撑开就不会省略。
- 一句话记牢：限行数管"切"，ellipsize 管"省略号"。

### 24. translationY 和 layout_marginTop —— 半对（误以为相对整个屏幕）
- 正确理解：
  - `translationY` 是绘制偏移，控件看着动了但布局位置没变，父容器不重排，常用于位移动画，还能画出父边界。
  - `layout_marginTop` 是真实外边距，参与测量和布局，改了整页会重排。
  - `translationY` 相对的是**自己原来的位置**，不是屏幕。
- 一句话记牢：动画用 translation，改布局用 margin。

### 25. textColorHint —— 不知道
- 正确理解：控制 hint 提示文字的颜色。不设时取主题默认值（通常半透明灰），深色背景上容易看不清，需要手动指定。
- 一句话记牢：hint 的灰色是 textColorHint 给的。

### 26. shape / selector / ripple —— 半对
- 我的答案：shape 是形状（矩形、圆形），另外两个没用过。
- 正确理解：
  - `shape`：画形状背景，圆角、描边、渐变、纯色。
  - `selector`：按状态切换不同 drawable（按下、不可点、选中），实现"按下去变色"。
  - `ripple`：点击水波纹，API 21+ 的标准点击反馈，`?attr/selectableItemBackground` 就是它。
- 一句话记牢：shape 画样子，selector 换状态，ripple 给反馈。

## XML 自评（2026-12-04）
- 基础属性（宽高、margin/padding、gravity、visibility）：约 8 分
- ConstraintLayout（0dp、bias、percent、ratio、chain）：约 6 分
- drawable 与资源引用（shape/selector/ripple、@font、srcCompat）：约 5 分
- 短板：资源怎么组织、文字排版细节（ellipsize、includeFontPadding、inputType）

## 九、与参考项目 MathGame-run 的 XML 差距

### 27. autoSize 三件套 —— 不知道
- `app:autoSizeTextType="uniform"` 打开自适应字号，在 `autoSizeMinTextSize` 与 `autoSizeMaxTextSize` 之间自动选一个能塞进控件的字号。
- 适用：容器尺寸固定、文字长度不固定（按钮、关卡标题、多语言）。
- 参考项目用了 76 次，本项目写死 textSize，字长会被截断。
- 一句话记牢：容器固定、文字不定，用 autoSize。

### 28. layout_constraintVertical_weight —— 半对（误以为是 0~1 比例）
- 是权重比值，和 LinearLayout 的 layout_weight 同类，不是 0~1 的比例。
- 前提：控件处于垂直链中，且高度写 `0dp`。weight 1 和 2 即按 1:2 分剩余高度。
- 一句话记牢：weight 是比值，0~1 的叫 percent / bias。

### 29. Guideline 与 layout_constraintGuide_percent —— 不知道
- Guideline 是不显示、不占空间的辅助线，只给别的控件当锚点。
- `layout_constraintGuide_percent="0.3"` 表示位于父容器 30% 处（竖向 Guideline 按宽度算）。
- 一句话记牢：按比例定位，用 Guideline，不写死 dp。

### 30. constraint_referenced_ids / Barrier / Group —— 不知道
- 写在 Barrier 或 Group 上，填写一组控件 id（逗号分隔）。
- Barrier：把一组控件最靠外的边变成虚拟边界，供其他控件约束，适合文字长度不定的避让。
- Group：批量控制可见性，改一个 Group 的 visibility，组内控件一起变。
- 一句话记牢：Barrier 管边界，Group 管批量显示。

### 31. layout_goneMarginStart —— 不知道
- 普通 margin 是约束目标存在时的距离；目标被设为 `GONE` 时，改用 goneMargin。
- 典型：错误提示 GONE 时，下面的输入框不要空出一大块。
- 一句话记牢：对方消失，就换 goneMargin。

### 32. android:lines 与 maxLines —— 不知道
- `maxLines="2"`：最多两行，只有一行时只占一行高度。
- `lines="2"`：固定占两行高度，即使只有一行字也留两行位置。
- 需要高度整齐、不跳动时用 lines；只防文字过长用 maxLines。
- 一句话记牢：maxLines 是上限，lines 是固定高度。

### 33. RelativeLayout 四条规则 —— 不知道
- `layout_below`：在目标下方 → 约束 `top_toBottomOf`
- `layout_toStartOf`：在目标起始边外侧 → 约束 `end_toStartOf`
- `layout_alignParentEnd`：贴父容器末端 → 约束 `end_toEndOf="parent"`
- `layout_centerVertical`：父容器垂直居中 → 上下都约束到 parent，bias 0.5
- 一句话记牢：规则式 RelativeLayout 与约束式 ConstraintLayout 能一一对应。

## 待补

- 第 1 轮第 5 题（错题为什么要先 findByQuestion 再决定 insert/update）当时没有作答，已讲解，需要自己复述一遍验证是否真的懂。
- 错题本每轮更新时，把新答错的条目追加到对应分类下，并在"最近更新"写上日期。
