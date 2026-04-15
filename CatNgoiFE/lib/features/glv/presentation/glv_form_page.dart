import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../data/glv_models.dart';
import '../data/glv_repository.dart';

class GlvFormPage extends ConsumerStatefulWidget {
  const GlvFormPage({super.key, this.glvId});

  final String? glvId;

  @override
  ConsumerState<GlvFormPage> createState() => _GlvFormPageState();
}

class _GlvFormPageState extends ConsumerState<GlvFormPage> {
  final _formKey = GlobalKey<FormState>();
  final _christianNameController = TextEditingController();
  final _fullNameController = TextEditingController();
  final _phoneController = TextEditingController();
  final _classesController = TextEditingController();
  String _position = 'ASSISTANT';
  String _status = 'ACTIVE';
  bool _isLeader = false;
  bool _submitting = false;
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) => _loadInitialData());
  }

  Future<void> _loadInitialData() async {
    if (widget.glvId == null) {
      setState(() => _loading = false);
      return;
    }

    final glv = await ref.read(glvRepositoryProvider).getById(widget.glvId!);
    if (!mounted) return;
    setState(() {
      _christianNameController.text = glv.christianName;
      _fullNameController.text = glv.fullName;
      _phoneController.text = glv.phoneNumber;
      _classesController.text = glv.classes.join(', ');
      _position = glv.position;
      _status = glv.status;
      _isLeader = glv.isLeader;
      _loading = false;
    });
  }

  @override
  void dispose() {
    _christianNameController.dispose();
    _fullNameController.dispose();
    _phoneController.dispose();
    _classesController.dispose();
    super.dispose();
  }

  List<String> get _parsedClasses {
    return _classesController.text
        .split(',')
        .map((item) => item.trim())
        .where((item) => item.isNotEmpty)
        .toList();
  }

  Future<void> _save() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() => _submitting = true);
    try {
      final repo = ref.read(glvRepositoryProvider);
      final payload = {
        'christianName': _christianNameController.text.trim(),
        'fullName': _fullNameController.text.trim(),
        'phoneNumber': _phoneController.text.trim(),
        'position': _position,
        'classes': _parsedClasses,
        'isLeader': _isLeader,
        'status': _status,
      };
      if (widget.glvId == null) {
        await repo.create(payload);
      } else {
        await repo.update(widget.glvId!, payload);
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
      appBar: AppBar(title: Text(widget.glvId == null ? 'Thêm GLV' : 'Sửa GLV')),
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
                      controller: _fullNameController,
                      decoration: const InputDecoration(labelText: 'Họ tên'),
                      validator: (value) =>
                          value == null || value.trim().isEmpty ? 'Nhập họ tên' : null,
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _phoneController,
                      decoration: const InputDecoration(labelText: 'SĐT'),
                      keyboardType: TextInputType.phone,
                    ),
                    const SizedBox(height: 12),
                    DropdownButtonFormField<String>(
                      initialValue: _position,
                      decoration: const InputDecoration(labelText: 'Chức vụ'),
                      items: glvPositionOptions
                          .map(
                            (value) => DropdownMenuItem(
                              value: value,
                              child: Text(glvPositionLabel(value)),
                            ),
                          )
                          .toList(),
                      onChanged: (value) => setState(() => _position = value ?? 'ASSISTANT'),
                    ),
                    const SizedBox(height: 12),
                    TextFormField(
                      controller: _classesController,
                      decoration: const InputDecoration(
                        labelText: 'Lớp phụ trách',
                        hintText: 'Thiếu 1, Thiếu 2, Nghĩa 1',
                      ),
                      maxLines: 2,
                      onChanged: (_) => setState(() {}),
                    ),
                    const SizedBox(height: 8),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: _parsedClasses.isEmpty
                          ? const [
                              Chip(
                                label: Text('Chưa có lớp'),
                              ),
                            ]
                          : _parsedClasses
                              .map((className) => Chip(label: Text(className)))
                              .toList(),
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
                    SwitchListTile(
                      value: _isLeader,
                      onChanged: (value) => setState(() => _isLeader = value),
                      title: const Text('Đánh dấu leader'),
                    ),
                    const SizedBox(height: 20),
                    FilledButton(
                      onPressed: _submitting ? null : _save,
                      child: _submitting
                          ? const SizedBox(
                              width: 18,
                              height: 18,
                              child: CircularProgressIndicator(strokeWidth: 2),
                            )
                          : const Text('Lưu'),
                    ),
                  ],
                ),
              ),
      ),
    );
  }
}
