
import pickle
import sys

file_path = r"c:\tools\spring_dev\workspace_boot\sunnysw\src\main\resources\predict_model\lgbm_features.pkl"

try:
    with open(file_path, "rb") as f:
        data = pickle.load(f)
        print("Data Type:", type(data))
        print("Data Content:", data)
except Exception as e:
    print(f"Error reading pickle file: {e}")
