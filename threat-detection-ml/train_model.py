import pandas as pd
from sklearn.model_selection import train_test_split
from sklearn.linear_model import LogisticRegression
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import (
    precision_score, recall_score, f1_score,
    confusion_matrix, classification_report
)
import joblib

# 1. Load data
df = pd.read_csv("login_events_dataset.csv")

FEATURES = ["failed_attempts", "login_hour", "new_ip", "new_device",
            "location_changed", "requests_per_minute"]
X = df[FEATURES]
y = df["is_suspicious"]

# 2. Split into train/test sets
X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, random_state=42, stratify=y
)

# 3. Train a Logistic Regression model (beginner-friendly baseline)
model = LogisticRegression(class_weight="balanced", max_iter=1000)
model.fit(X_train, y_train)

# 4. Evaluate
y_pred = model.predict(X_test)

print("=== Logistic Regression ===")
print("Precision:", precision_score(y_test, y_pred))
print("Recall:", recall_score(y_test, y_pred))
print("F1-score:", f1_score(y_test, y_pred))
print("\nConfusion Matrix:")
print(confusion_matrix(y_test, y_pred))
print("\nFull report:\n", classification_report(y_test, y_pred))

# 5. Also try Random Forest for comparison
rf_model = RandomForestClassifier(
    n_estimators=100,
    class_weight="balanced",
    random_state=42
)
rf_model.fit(X_train, y_train)
rf_pred = rf_model.predict(X_test)

print("\n=== Random Forest ===")
print("Precision:", precision_score(y_test, rf_pred))
print("Recall:", recall_score(y_test, rf_pred))
print("F1-score:", f1_score(y_test, rf_pred))
print("\nConfusion Matrix:")
print(confusion_matrix(y_test, rf_pred))

# 6. Save the better-performing model
joblib.dump(rf_model, "threat_model.pkl")

# Save feature importances so the API can explain individual predictions
feature_importances = dict(zip(FEATURES, rf_model.feature_importances_))
joblib.dump(feature_importances, "feature_importances.pkl")

print("\nFeature importances:")
for feature, importance in sorted(feature_importances.items(), key=lambda x: -x[1]):
    print(f"  {feature}: {importance:.4f}")
    
joblib.dump(FEATURES, "model_features.pkl")

print("\nModel saved as threat_model.pkl")