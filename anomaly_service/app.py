from flask import Flask, request, jsonify
import numpy as np
import model_store
import logging
import glob
import os

app = Flask(__name__)
logging.basicConfig(level=logging.INFO)

@app.route('/score', methods=['POST'])
def score():
    try:
        data = request.json
        user_id = data.get('userId')
        features = data.get('features')
        
        # [avgDwellMs, stdDevDwellMs, avgFlightMs, mouseSpeed, sessionDurationMs, requestsPerMinute]
        x = np.array([[
            features['avgDwellMs'], features['stdDevDwellMs'], features['avgFlightMs'],
            features['mouseSpeed'], features['sessionDurationMs'], features['requestsPerMinute']
        ]])
        
        model = model_store.get_model(user_id)
        if not model:
            # Training fallback: Use this sample + some noise to bootstrap a model
            app.logger.info(f"Bootstrapping Isolation Forest for user {user_id}")
            noise = np.random.normal(0, 2, (30, 6))
            training_data = x + noise
            model = model_store.train_new_model(user_id, training_data)
        
        # raw_score: higher is more normal, lower is more anomalous
        raw_score = model.decision_function(x)[0]
        
        # Normalise to 0.0 - 1.0 (where 1.0 is highly anomalous)
        # IsolationForest decision_function returns values approx in [-0.5, 0.5]
        anomaly_score = 1.0 - ((raw_score + 0.5) / 1.0)
        anomaly_score = max(0, min(1, anomaly_score))
        
        return jsonify({
            "userId": user_id,
            "isolationScore": float(anomaly_score),
            "status": "SUCCESS"
        })
    except Exception as e:
        app.logger.error(f"Scoring error: {str(e)}")
        return jsonify({"status": "ERROR", "reason": str(e)}), 500

@app.route('/train', methods=['POST'])
def train():
    data = request.json
    user_id = data.get('userId')
    data_points = data.get('dataPoints')
    model_store.train_new_model(user_id, data_points)
    return jsonify({"status": "TRAINED", "userId": user_id})

@app.route('/health', methods=['GET'])
def health():
    return jsonify({"status": "UP", "models_loaded": len(glob.glob("models/*.joblib"))})

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=8081)
