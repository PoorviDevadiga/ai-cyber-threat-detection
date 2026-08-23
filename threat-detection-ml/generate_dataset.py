import pandas as pd
import numpy as np

np.random.seed(42)  # reproducibility

def generate_normal_events(n):
    return pd.DataFrame({
        "failed_attempts": np.random.poisson(0.3, n),
        "login_hour": np.random.normal(14, 4, n).clip(0, 23).astype(int),
        "new_ip": np.random.choice([0, 1], n, p=[0.9, 0.1]),
        "new_device": np.random.choice([0, 1], n, p=[0.92, 0.08]),
        "location_changed": np.random.choice([0, 1], n, p=[0.95, 0.05]),
        "requests_per_minute": np.random.normal(10, 5, n).clip(1, 40),
        "is_suspicious": 0
    })

def generate_suspicious_events(n):
    return pd.DataFrame({
        "failed_attempts": np.random.poisson(15, n),
        "login_hour": np.random.choice(
            list(range(0, 6)) + list(range(22, 24)), n
        ),
        "new_ip": np.random.choice([0, 1], n, p=[0.2, 0.8]),
        "new_device": np.random.choice([0, 1], n, p=[0.3, 0.7]),
        "location_changed": np.random.choice([0, 1], n, p=[0.4, 0.6]),
        "requests_per_minute": np.random.normal(150, 60, n).clip(20, 500),
        "is_suspicious": 1
    })

# Deliberately imbalanced — like real security data, most traffic is normal
normal = generate_normal_events(1800)
suspicious = generate_suspicious_events(200)

dataset = pd.concat([normal, suspicious], ignore_index=True)
dataset = dataset.sample(frac=1, random_state=42).reset_index(drop=True)

dataset.to_csv("login_events_dataset.csv", index=False)

print(f"Dataset created: {len(dataset)} rows")
print(dataset["is_suspicious"].value_counts())