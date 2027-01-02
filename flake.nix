{
  description = "Todays Outfit - environnement Android et Waydroid";

  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";

  outputs = { nixpkgs, ... }:
    let
      systems = [ "x86_64-linux" "aarch64-linux" ];
      forEachSystem = f: nixpkgs.lib.genAttrs systems (system:
        let
          pkgs = import nixpkgs {
            inherit system;
            config = {
              allowUnfree = true;
              android_sdk.accept_license = true;
            };
          };
          android = pkgs.androidenv.composeAndroidPackages {
            platformVersions = [ "37" ];
            includeCmake = false;
          };
        in
        f pkgs android);

      sdkSetup = android: ''
        # AGP peut installer des paquets : le SDK du store Nix est en lecture seule.
        sdk="$HOME/.cache/todays-outfit/android-sdk"
        mkdir -p "$sdk/licenses"
        chmod -R u+w "$sdk"
        cp "${android.androidsdk}/libexec/android-sdk/licenses/"* "$sdk/licenses/"
        export ANDROID_HOME="$sdk"
        export ANDROID_SDK_ROOT="$sdk"
        sdkmanager --sdk_root="$sdk" "platforms;android-37.0" "build-tools;36.0.0" "platform-tools"
        chmod -R u+w "$sdk"
      '';
    in
    {
      devShells = forEachSystem (pkgs: android: {
        default = pkgs.mkShell {
          packages = [
            pkgs.jdk21
            pkgs.coreutils
            android.androidsdk
            android.platform-tools
          ];

          JAVA_HOME = pkgs.jdk21.home;
          shellHook = sdkSetup android;
        };
      });

      apps = forEachSystem (pkgs: android: {
        waydroid = {
          type = "app";
          meta.description = "Compile, installe et lance Todays Outfit sur Waydroid";
          program = "${pkgs.writeShellApplication {
            name = "todays-outfit-waydroid";
            runtimeInputs = [
              pkgs.jdk21
              pkgs.coreutils
              android.androidsdk
              android.platform-tools
            ];
            runtimeEnv = {
              JAVA_HOME = pkgs.jdk21.home;
            };
            text = sdkSetup android + ''
              bash ./gradlew -Dorg.gradle.java.home="$JAVA_HOME" -Dorg.gradle.java.installations.paths="$JAVA_HOME" -Dorg.gradle.java.installations.auto-download=false assembleDebug
              waydroid adb connect
              adb install -r app/build/outputs/apk/debug/app-debug.apk
              adb shell am start -n com.todaysoutfit.app/.MainActivity
            '';
          }}/bin/todays-outfit-waydroid";
        };
      });
    };
}
