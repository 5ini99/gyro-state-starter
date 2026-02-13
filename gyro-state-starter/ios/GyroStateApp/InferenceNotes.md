# Core ML 接入说明（下一步）

训练脚本中每个窗口会提取固定长度特征向量（`feature_dim`）。
你在 iOS 端推理时必须复现同样的特征提取逻辑。

## 步骤
1. 将 `StateClassifier.mlmodel` 拖入 Xcode 工程
2. 生成的模型类名通常是 `StateClassifier`
3. 维护一个 50 点窗口（25Hz 下约 2 秒）
4. 对窗口计算与 Python 一致的统计特征
5. 将特征按 f0..fN 输入模型

## 伪代码
```swift
let model = try StateClassifier(configuration: .init())
let feats: [Double] = extractFeatures(window) // 与 Python 对齐
let input = try MLMultiArray(shape: [NSNumber(value: feats.count)], dataType: .double)
for i in 0..<feats.count { input[i] = NSNumber(value: feats[i]) }

// 如果生成类是字典输入，就按自动生成接口传 f0,f1...
// 若你愿意，我下一步可以给你一版完整可编译的 iOS 推理类。
```

## 重要
- 训练和推理特征必须一模一样（顺序、公式、窗口大小）
- 先做 5 类，再逐步增加类别
- 实时输出要做平滑（如最近 3-5 次投票）
