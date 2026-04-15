import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../data/auth_models.dart';
import 'auth_controller.dart';

final sessionControllerProvider =
    NotifierProvider<AuthController, AuthState>(AuthController.new);
