# Startup fix: 0.1.1-beta1 (versionCode 2)

Root code defect: execSQL was called with PRAGMA journal_mode=DELETE and PRAGMA secure_delete=ON. Both setters return a row. SQLCipher Android's native execution path expects SQLITE_DONE and rejects SQLITE_ROW for execSQL. Use compiled statements and simpleQueryForString / simpleQueryForLong instead. PRAGMA temp_store=MEMORY returns no data and remains an execSQL operation.

No destructive recovery is used. Existing wrapped key preferences, Android Keystore alias, encrypted database path, schema and signing identity are unchanged. Opening an existing/partially initialized database reruns the idempotent setup. Setup exceptions close the opened handle. Diagnostics show the failed stage and exception details, without intentionally logging data or keys.

Regression: python3 tests/startup_regression.py. It uses the host SQLite C API to model the exact native row/done execution contract. It reproduces both original failures, then applies current source statements to a test database twice and checks settings, FTS, page/bookmark retention and integrity. This is a host regression, not Android native encryption/device validation.

Primary references:
- https://developer.android.com/reference/android/database/sqlite/SQLiteDatabase#execSQL(java.lang.String)
- https://www.sqlite.org/pragma.html#pragma_journal_mode
- Bundled SQLCipher sources: SQLiteDatabase.executeSql calls SQLiteStatement.executeUpdateDelete; SQLiteConnection.setJournalMode uses executeForString for journal_mode.

Release: min SDK 29 / target 35 / compile 37; package com.onionz.app; version 0.1.1-beta1; versionCode 2. Install as an update without uninstalling.
