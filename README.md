# Project Management Java App

Simple Java Swing app with sign up / login and a dashboard for adding/assigning/viewing projects per department.

How to compile and run (Windows PowerShell):

1. Open PowerShell and change to project folder:

```powershell
cd C:\Users\athar\OneDrive\Desktop\oops_project
```

2. Start MongoDB locally, or set `MONGODB_URI` and `MONGODB_DB` to point to your MongoDB instance.

3. Compile:

```powershell
javac -cp "lib/*" -d out -sourcepath src src\Main.java src\LoginFrame.java src\DashboardFrame.java src\DBHelper.java src\MongoDBHelper.java src\ProfileDialog.java src\models\*.java
```

4. Run:

```powershell
java -cp "out;lib/*" Main
```

Default MongoDB settings:

- `MONGODB_URI=mongodb://localhost:27017`
- `MONGODB_DB=oops_project`

If the MongoDB collections are empty, the app will try a one-time import from the legacy `.ser` files in `data/`.

Notes:
- This now uses MongoDB for persistence.
- Passwords are stored as SHA-256 hashes.
