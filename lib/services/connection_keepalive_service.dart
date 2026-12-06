import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

/// Связь с нативной службой MeshKeepAliveService (только Android).
class ConnectionKeepAliveService {
  static const _channel = MethodChannel('meshcore_sar/keepalive');

  static bool get _isAndroid =>
      !kIsWeb && defaultTargetPlatform == TargetPlatform.android;

  static Future<void> start(String deviceName) async {
    if (!_isAndroid) return;
    try {
      await _channel.invokeMethod('start', {'text': 'Connected: $deviceName'});
    } catch (e) {
      debugPrint('⚠️ KeepAlive start failed: $e');
    }
  }

  static Future<void> stop() async {
    if (!_isAndroid) return;
    try {
      await _channel.invokeMethod('stop');
    } catch (e) {
      debugPrint('⚠️ KeepAlive stop failed: $e');
    }
  }

  /// Свернуть приложение вместо закрытия (кнопка «Назад»).
  static Future<void> moveToBack() async {
    if (!_isAndroid) return;
    try {
      await _channel.invokeMethod('moveToBack');
    } catch (e) {
      debugPrint('⚠️ moveToBack failed: $e');
    }
  }
}
