from flask import Flask, request, jsonify
import joblib
import numpy as np

app = Flask(__name__)

# Load model and feature order ONCE at startup
model = joblib.load("threat_model.pkl")
FEATURES = joblib.load("model_features.pkl")


@app.route("/health", methods=["GET"])
def health():
    return jsonify({"status": "ML service is running"})


@app.route("/predict", methods=["POST"])
def predict():
    data = request.get_json()

    # Validate all required features are present
    missing = [f for f in FEATURES if f not in data]
    if missing:
        return jsonify({"error": f"Missing features: {missing}"}), 400

    # Build feature vector in the exact order the model was trained on
    feature_vector = np.array([[data[f] for f in FEATURES]])

    prediction = model.predict(feature_vector)[0]
    probability = model.predict_proba(feature_vector)[0][1]

    return jsonify({
        "prediction": "suspicious" if prediction == 1 else "normal",
        "suspicious_probability": round(float(probability), 4),
        "model_version": "random_forest_v1"
    })


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)