import joblib
import os
from sklearn.ensemble import IsolationForest
import numpy as np

MODEL_DIR = "models"
if not os.path.exists(MODEL_DIR):
    os.makedirs(MODEL_DIR)

def get_model(user_id):
    path = os.path.join(MODEL_DIR, f"{user_id}.joblib")
    if os.path.exists(path):
        return joblib.load(path)
    return None

def save_model(user_id, model):
    path = os.path.join(MODEL_DIR, f"{user_id}.joblib")
    joblib.dump(model, path)

def train_new_model(user_id, data_points):
    X = np.array(data_points)
    # contamination=0.1 means we expect 10% outliers in training
    model = IsolationForest(n_estimators=100, contamination=0.1, random_state=42)
    model.fit(X)
    save_model(user_id, model)
    return model
