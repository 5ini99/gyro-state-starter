# Gyro State Starter

iPhone 传感器状态识别最小可行项目：
- `ios/`：SwiftUI + CoreMotion 数据采集与实时窗口输出
- `python/`：训练分类器、导出 Core ML 模型

## 目标分类（建议）
- standing
- walking
- running
- in_vehicle
- sitting

## 快速流程
1. iOS 端采集 CSV（带标签）
2. Python 训练 baseline 模型
3. 导出 `.mlmodel`
4. iOS 端接入 CoreML 推理

---

## CSV 字段
`timestamp,ax,ay,az,gx,gy,gz,label`

- `a*`: 加速度（g）
- `g*`: 陀螺仪（rad/s）

## 建议采样
- 25Hz（`updateInterval = 1/25`）
- 窗口 2 秒（50 点）
- 窗口重叠 50%（步长 1 秒）

## Python 环境
```bash
cd python
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
```

## 训练
```bash
python train.py --csv data/sensor.csv --window 50 --stride 25
```

## 导出 Core ML
```bash
python export_coreml.py --model models/state_clf.joblib --out models/StateClassifier.mlmodel
```

> 说明：示例用 sklearn + coremltools，先追求可跑通。
