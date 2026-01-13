from flask import Flask, request, jsonify
import joblib
import pandas as pd
import logging
from datetime import datetime

# ===========================
# 0. Logging 설정
# ===========================
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s | %(levelname)s | %(message)s",
    handlers=[
        logging.StreamHandler(),              # 콘솔 출력
        logging.FileHandler("pv_predict.log") # 파일 저장
    ]
)

logger = logging.getLogger(__name__)

# ===========================
# 1. 모델 & feature 로드
# ===========================
#MODEL_PATH = "lgbm_pv_gpu_optuna.pkl"
MODEL_PATH = "lgbm_pv_gpu_optuna_RS.pkl"
FEATURE_PATH = "lgbm_features.pkl"

logger.info("Loading model and feature list...")
model = joblib.load(MODEL_PATH)
feature_cols = joblib.load(FEATURE_PATH)
logger.info(f"Model loaded: {MODEL_PATH}")
logger.info(f"Feature count: {len(feature_cols)}")

app = Flask(__name__)

# ===========================
# 2. 헬퍼: 입력 JSON → DataFrame 변환
# ===========================
def preprocess_input(data):
    """
    data: dict 또는 dict 리스트
    return: 예측에 사용할 DataFrame
    """

    # 단일 dict → list
    if isinstance(data, dict):
        records = [data]
    elif isinstance(data, list):
        records = data
    else:
        raise ValueError("JSON 형식이 dict 또는 list가 아닙니다.")

    df = pd.DataFrame(records)

    logger.info(f"Raw input DataFrame columns: {df.columns.tolist()}")

    # date 처리
    if "date" not in df.columns:
        raise ValueError("입력 JSON에 'date' 필드가 필요합니다. (YYYY-MM-DD)")

    df["date"] = pd.to_datetime(df["date"])
    df["day_of_year"] = df["date"].dt.dayofyear
    df["month"] = df["date"].dt.month
    df["weekday"] = df["date"].dt.weekday

    # feature 누락 체크
    missing = [c for c in feature_cols if c not in df.columns]
    if missing:
        raise ValueError(f"다음 필드가 누락되었습니다: {missing}")

    X = df[feature_cols]

    logger.info(f"Preprocessed input shape: {X.shape}")

    logger.info("Feature cols used:")
    logger.info(X.head())
    logger.info(X.nunique())

    return X

# ===========================
# 3. 예측 엔드포인트
# ===========================
@app.route("/predict", methods=["POST"])
def predict():
    try:
        start_time = datetime.now()

        data = request.get_json()
        if data is None:
            return jsonify({"error": "JSON Body가 없습니다."}), 400

        logger.info("========================================")
        logger.info("Prediction request received")
        logger.info(f"Request payload: {data}")

        X = preprocess_input(data)
        preds = model.predict(X)

        logger.info(f"Prediction result (raw): {preds.tolist()}")

        # 단건 / 다건 구분
        if isinstance(data, dict):
            response = {
                "generated_pred": float(preds[0])
            }
        else:
            response = {
                "generated_pred_list": [float(v) for v in preds]
            }

        elapsed_ms = (datetime.now() - start_time).total_seconds() * 1000

        logger.info(f"Response payload: {response}")
        logger.info(f"Prediction latency: {elapsed_ms:.2f} ms")
        logger.info("========================================")

        return jsonify(response)

    except Exception as e:
        logger.exception("Prediction error occurred")
        return jsonify({"error": str(e)}), 400

# ===========================
# 4. 서버 실행 - 서버 띄워서 굳이 필요x
# ===========================
if __name__ == "__main__":
    logger.info("Starting PV prediction server...")
    # Port changed to 5002 as requested by user
    app.run(host="0.0.0.0", port=5002, debug=True)
