# Mock backend

Fake REST server used to test sync.

1. Create `db.json` in this folder containing: `{ "issues": [] }`
2. Run: `npx json-server@0.17.4 --watch db.json --host 127.0.0.1 --port 3000`
3. The Android emulator reaches it at `http://10.0.2.2:3000/`
