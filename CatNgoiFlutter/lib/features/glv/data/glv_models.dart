class GlvMember {
  const GlvMember({
    required this.id,
    required this.christianName,
    required this.fullName,
    required this.phoneNumber,
    required this.position,
    required this.classes,
    required this.isLeader,
    required this.status,
  });

  final String id;
  final String christianName;
  final String fullName;
  final String phoneNumber;
  final String position;
  final List<String> classes;
  final bool isLeader;
  final String status;

  String get name => fullName;

  String get role => position;

  String get phone => phoneNumber;

  String get className => classes.isEmpty ? '' : classes.first;

  bool get isActive => status.toUpperCase() == 'ACTIVE';

  String get primaryClassLabel => classes.isEmpty ? 'Chưa phân công' : classes.first;

  GlvMember copyWith({
    String? id,
    String? christianName,
    String? fullName,
    String? phoneNumber,
    String? position,
    List<String>? classes,
    bool? isLeader,
    String? status,
  }) {
    return GlvMember(
      id: id ?? this.id,
      christianName: christianName ?? this.christianName,
      fullName: fullName ?? this.fullName,
      phoneNumber: phoneNumber ?? this.phoneNumber,
      position: position ?? this.position,
      classes: classes ?? this.classes,
      isLeader: isLeader ?? this.isLeader,
      status: status ?? this.status,
    );
  }
}

const glvPositionOptions = <String>[
  'MAIN_TEACHER',
  'ASSISTANT',
  'COORDINATOR',
];

String glvPositionLabel(String position) {
  switch (position) {
    case 'MAIN_TEACHER':
      return 'MAIN_TEACHER';
    case 'ASSISTANT':
      return 'ASSISTANT';
    case 'COORDINATOR':
      return 'COORDINATOR';
    default:
      return position;
  }
}

String glvStatusLabel(String status) {
  return status.toUpperCase() == 'ACTIVE' ? 'ACTIVE' : 'INACTIVE';
}
