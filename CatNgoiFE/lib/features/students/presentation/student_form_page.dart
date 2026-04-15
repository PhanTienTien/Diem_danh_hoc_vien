import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../data/student_repository.dart';

class StudentFormPage extends ConsumerStatefulWidget {
  const StudentFormPage({super.key, this.studentId});

  final String? studentId;

  @override
  ConsumerState<StudentFormPage> createState() => _StudentFormPageState();
}

class _StudentFormPageState extends ConsumerState<StudentFormPage> {
  final _formKey = GlobalKey<FormState>();
  final _christianNameController = TextEditingController();
  final _nameController = TextEditingController();
  final _codeController = TextEditingController();
  final _classNameController = TextEditingController();
  final _birthdayController = TextEditingController();
  final _phoneController = TextEditingController();
  final _noteController = TextEditingController();
  String _gender = 'Nam';
  String _status = 'ACTIVE';
  bool _submitting = false;
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) => _loadInitialData());
  }

  Future<void> _loadInitialData() async {
    if (widget.studentId == null) {
      setState(() => _loading = false);
      return;
    }
    final student = await ref.read(studentRepositoryProvider).getStudentById(widget.studentId!);
    if (!mounted) return;
    setState(() {
      _christianNameController.text = student.christianName;
      _nameController.text = student.name;
      _codeController.text = student.code;
      _classNameController.text = student.className;
      _birthdayController.text = student.birthday;
      _phoneController.text = student.phone ?? '';
      _noteController.text = student.note ?? '';
      _gender = student.gender;
      _status = student.status.toUpperCase();
      _loading = false;
    });
  }

  @override
  void dispose() {
    _christianNameController.dispose();
    _nameController.dispose();
    _codeController.dispose();
    _classNameController.dispose();
    _birthdayController.dispose();
    _phoneController.dispose();
    _noteController.dispose();
    super.dispose();
  }

  Future<void> _save() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() => _submitting = true);
    try {
      final repo = ref.read(studentRepositoryProvider);
      final payload = {
        'christianName': _christianNameController.text.trim(),
        'name': _nameController.text.trim(),
        'code': _codeController.text.trim(),
        'className': _classNameController.text.trim(),
        'gender': _gender,
        'birthday': _birthdayController.text.trim(),
        'phone': _phoneController.text.trim(),
        'note': _noteController.text.trim(),
        'status': _status,
        'qrCode': 'QR-${_codeController.text.trim()}',
      };
      if (widget.studentId == null) {
        await repo.createStudent(payload);
      } else {
        await repo.updateStudent(widget.studentId!, payload);
      }
      if (!mounted) return;
      context.pop(true);
    } catch (error) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(error.toString())),
      );
    } finally {
      if (mounted) setState(() => _submitting = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text(widget.studentId == null ? 'Thêm thiếu nhi' : 'Sửa thiếu nhi')),
      body: Padding(
        padding: const EdgeInsets.all(20),
        child: _loading
            ? const Center(child: CircularProgressIndicator())
            : Form(
                key: _formKey,
                child: ListView(
                  children: [
                    TextFormField(
                      controller: _christianNameController,
                      decoration: const InputDecoration(labelText: 'Tên thánh'),
                      validator: (value) =>
                          value == null || value.trim().isEmpty ? 'Nhập tên thánh' : null,
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _nameController,
                      decoration: const InputDecoration(labelText: 'Họ tên'),
                      validator: (value) =>
                          value == null || value.trim().isEmpty ? 'Nhập họ tên' : null,
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _codeController,
                      decoration: const InputDecoration(labelText: 'Mã học viên'),
                      validator: (value) => value == null || value.trim().isEmpty ? 'Nhập mã' : null,
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _classNameController,
                      decoration: const InputDecoration(labelText: 'Tên lớp'),
                    ),
                    const SizedBox(height: 12),
                    DropdownButtonFormField<String>(
                      initialValue: _gender,
                      items: const [
                        DropdownMenuItem(value: 'Nam', child: Text('Nam')),
                        DropdownMenuItem(value: 'Nữ', child: Text('Nữ')),
                      ],
                      onChanged: (value) => setState(() => _gender = value ?? 'Nam'),
                    ),
                    const SizedBox(height: 12),
                    DropdownButtonFormField<String>(
                      initialValue: _status,
                      decoration: const InputDecoration(labelText: 'Trạng thái'),
                      items: const [
                        DropdownMenuItem(value: 'ACTIVE', child: Text('ACTIVE')),
                        DropdownMenuItem(value: 'INACTIVE', child: Text('INACTIVE')),
                      ],
                      onChanged: (value) => setState(() => _status = value ?? 'ACTIVE'),
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _birthdayController,
                      decoration: const InputDecoration(labelText: 'Ngày sinh'),
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _phoneController,
                      decoration: const InputDecoration(labelText: 'SĐT PH'),
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _noteController,
                      decoration: const InputDecoration(labelText: 'Ghi chú'),
                      maxLines: 2,
                    ),
                    const SizedBox(height: 20),
                    FilledButton(
                      onPressed: _submitting ? null : _save,
                      child: _submitting ? const CircularProgressIndicator() : const Text('Lưu'),
                    ),
                  ],
                ),
              ),
      ),
    );
  }
}
