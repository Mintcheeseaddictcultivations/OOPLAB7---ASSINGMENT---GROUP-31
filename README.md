Before compiling the application, open PowerShell in the project folder and run:

```powershell
Get-ChildItem -Path "javafx-sdk-27" -Recurse | Unblock-File
```

This removes the Windows security block from downloaded JavaFX files.


# My Shop App

This is a little shop game on your computer.
You type numbers and words, and the shop talks back!

## What you need
1. **Java** (17 or newer).
2. **JavaFX** (free download from Gluon, so the app can draw pictures).

## How to start
Open the terminal inside this folder (the folder that has `src` inside).

**1. Get the app ready:**
```bash
mkdir -p out
```
```
javac --module-path "javafx-sdk-27/lib" --add-modules javafx.controls,javafx.swing -d out src/*.java
```

**2. Open the shop:**
```bash
java --module-path "javafx-sdk-27/lib" --add-modules javafx.controls,javafx.swing -cp out Main
```
If you use Java 24 or newer:
```bash
java --enable-native-access=javafx.graphics --module-path "javafx-sdk-27/lib" --add-modules javafx.controls,javafx.swing -cp out Main
```
*(If your JavaFX is in another place, change `"javafx-sdk-27/lib"` to your JavaFX `lib` folder.)*

## How to play
- **Boss login (Admin):** type `1`, then type `admin admin123`.
- **Add shop items:** put `.csv` files inside `data/product/` before you start.
- **Pictures & save files:** the app makes a `data/` folder by itself. Chart pictures go inside `data/figure/`.
