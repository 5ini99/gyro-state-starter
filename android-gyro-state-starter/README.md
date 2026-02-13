# Android Gyro State Starter

先做 Android 版本：基于传感器判断 `standing / walking / running / in_vehicle / sitting`。

## 技术路线（对你友好）
- Android 端：Kotlin + SensorManager（采集）
- 模型端：Python 训练（sklearn）
- Android 推理：先用规则/阈值基线，再升级 TFLite

## 目录
- `android/`：Android 采集器代码骨架
- `python/`：训练脚本（窗口特征 + 随机森林）

## 第一步（建议）
先只做采集：
1. Android Studio 新建 Empty Views Activity 或 Empty Activity
2. 把 `android/app/src/main/java/com/example/gyrostate/` 下文件拷进项目
3. 真机运行，采集 CSV

CSV 字段：
`timestamp,ax,ay,az,gx,gy,gz,label`

## Python
```bash
cd python
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
python train.py --csv data/sensor.csv --window 50 --stride 25
```
