import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../../core/storage/storage_providers.dart';
import '../application/auth_providers.dart';

class OtpPage extends ConsumerStatefulWidget {
  const OtpPage({super.key, this.email});

  final String? email;

  @override
  ConsumerState<OtpPage> createState() => _OtpPageState();
}

class _OtpPageState extends ConsumerState<OtpPage> {
  final _formKey = GlobalKey<FormState>();
  final _otpController = TextEditingController();
  Timer? _timer;
  int _secondsRemaining = 60;
  bool _busy = false;
  String? _email;

  @override
  void initState() {
    super.initState();
    _resolveEmail();
    _startCountdown();
  }

  Future<void> _resolveEmail() async {
    final storage = ref.read(secureStorageServiceProvider);
    final saved = await storage.readPendingOtpEmail();
    if (!mounted) return;
    setState(() {
      _email = widget.email ?? saved ?? '';
    });
  }

  void _startCountdown() {
    _timer?.cancel();
    _secondsRemaining = 60;
    _timer = Timer.periodic(const Duration(seconds: 1), (timer) {
      if (!mounted) return;
      if (_secondsRemaining == 0) {
        timer.cancel();
        setState(() {});
        return;
      }
      setState(() => _secondsRemaining--);
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    _otpController.dispose();
    super.dispose();
  }

  Future<void> _verify() async {
    if (!_formKey.currentState!.validate() || (_email ?? '').isEmpty) return;
    setState(() => _busy = true);
    try {
      final result = await ref.read(sessionControllerProvider.notifier).verifyOtp(
            email: _email!,
            otp: _otpController.text.trim(),
          );
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(result.message)),
      );
      context.go('/login');
    } catch (error) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(error.toString())),
      );
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _resend() async {
    if ((_email ?? '').isEmpty || _secondsRemaining > 0) return;
    setState(() => _busy = true);
    try {
      final result = await ref.read(sessionControllerProvider.notifier).resendOtp(email: _email!);
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(result.message)),
      );
      _startCountdown();
    } catch (error) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(error.toString())),
      );
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final email = _email ?? '';
    return Scaffold(
      appBar: AppBar(title: const Text('Xác thực OTP')),
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(24),
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 480),
              child: Card(
                child: Padding(
                  padding: const EdgeInsets.all(24),
                  child: Form(
                    key: _formKey,
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.stretch,
                      children: [
                        Text('Nhập mã OTP', style: Theme.of(context).textTheme.headlineSmall),
                        const SizedBox(height: 8),
                        Text(email.isEmpty ? 'Email chưa được xác định' : 'OTP đã gửi đến $email'),
                        const SizedBox(height: 16),
                        TextFormField(
                          controller: _otpController,
                          keyboardType: TextInputType.number,
                          maxLength: 6,
                          decoration: const InputDecoration(labelText: 'OTP 6 số'),
                          validator: (value) {
                            if (value == null || value.trim().length != 6) {
                              return 'Nhập đúng 6 số';
                            }
                            return null;
                          },
                        ),
                        const SizedBox(height: 16),
                        FilledButton(
                          onPressed: _busy ? null : _verify,
                          child: _busy
                              ? const SizedBox(
                                  height: 18,
                                  width: 18,
                                  child: CircularProgressIndicator(strokeWidth: 2),
                                )
                              : const Text('Xác thực'),
                        ),
                        TextButton(
                          onPressed: _busy || _secondsRemaining > 0 ? null : _resend,
                          child: Text(
                            _secondsRemaining > 0
                                ? 'Gửi lại sau $_secondsRemaining giây'
                                : 'Gửi lại OTP',
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}
