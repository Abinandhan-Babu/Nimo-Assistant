import 'package:flutter/services.dart';

/// Thin wrapper around the Android implementation.
/// All Android-only operations are invoked through this channel.
class AssistantBridge {
  AssistantBridge._();

  static const MethodChannel _channel =
      MethodChannel('app.touchassistant/native');

  static Future<bool> get accessibilityEnabled async =>
      await _channel.invokeMethod<bool>('isAccessibilityEnabled') ?? false;

  static Future<bool> get overlayPermissionGranted async =>
      await _channel.invokeMethod<bool>('hasOverlayPermission') ?? false;

  static Future<bool> get isOverlayRunning async =>
      await _channel.invokeMethod<bool>('isOverlayRunning') ?? false;

  static Future<void> openAccessibilitySettings() =>
      _channel.invokeMethod<void>('openAccessibilitySettings');

  static Future<void> openSystemSettings(String target) =>
      _channel.invokeMethod<void>('openSystemSettings', {'target': target});

  static Future<void> openOverlaySettings() =>
      _channel.invokeMethod<void>('openOverlaySettings');

  static Future<bool> startFloatingAssistant() async =>
      await _channel.invokeMethod<bool>('startOverlay') ?? false;

  static Future<void> stopFloatingAssistant() =>
      _channel.invokeMethod<void>('stopOverlay');

  static Future<bool> performAction(String action) async =>
      await _channel.invokeMethod<bool>('performAction', {'action': action}) ??
      false;

  static Future<bool> get cameraPermissionGranted async =>
      await _channel.invokeMethod<bool>('hasCameraPermission') ?? false;

  static Future<void> requestCameraPermission() =>
      _channel.invokeMethod<void>('requestCameraPermission');

  static Future<bool> toggleTorch() async {
    if (!await cameraPermissionGranted) {
      await requestCameraPermission();
      return false;
    }
    return await _channel.invokeMethod<bool>('toggleTorch') ?? false;
  }

  static Future<List<String>> getAssistantActions() async {
    final result = await _channel.invokeListMethod<String>('getAssistantActions');
    return result ?? const ['torch', 'screenshot', 'lock', 'power', 'notifications', 'back'];
  }

  static Future<void> setAssistantActions(List<String> actions) =>
      _channel.invokeMethod<void>('setAssistantActions', {'actions': actions});

  static Future<double> getScreenCornerRadius() async =>
      await _channel.invokeMethod<double>('getScreenCornerRadius') ?? 44.0;

  static Future<Map<String, dynamic>> getAssistantSettings() async {
    final res = await _channel.invokeMapMethod<String, dynamic>('getAssistantSettings');
    return res ??
        <String, dynamic>{
          'bubbleSize': 'medium',
          'idleOpacity': 0.92,
          'hubTheme': 'dark',
          'snapToEdge': true,
          'haptics': true,
          'autoDim': false,
        };
  }

  static Future<void> setAssistantSettings(Map<String, dynamic> settings) =>
      _channel.invokeMethod<void>('setAssistantSettings', settings);
}
