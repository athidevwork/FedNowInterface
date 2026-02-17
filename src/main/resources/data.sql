
MERGE INTO fednow_keys (key_id, key_material, expiry, local) KEY(key_id) VALUES
('local-test-1', 'TEST-KEY-MATERIAL-1', DATEADD('DAY', 90, CURRENT_DATE), TRUE),
('fednow-test-1', 'FEDNOW-KEY-MATERIAL-1', DATEADD('DAY', 180, CURRENT_DATE), FALSE);

MERGE INTO health_check (timestamp, status) KEY(timestamp) VALUES (CURRENT_TIMESTAMP, 'INITIALIZED');
