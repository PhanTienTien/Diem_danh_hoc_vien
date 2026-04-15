typedef JsonMap = Map<String, dynamic>;

class JsonHelper {
  const JsonHelper._();

  static JsonMap asMap(dynamic value) {
    if (value is JsonMap) {
      return value;
    }
    if (value is Map) {
      return value.map(
        (key, dynamicValue) => MapEntry(key.toString(), dynamicValue),
      );
    }
    return <String, dynamic>{};
  }

  static List<dynamic> asList(dynamic value) {
    if (value is List<dynamic>) {
      return value;
    }
    return const [];
  }

  static List<JsonMap> listOfMaps(dynamic value) {
    return asList(value).map(asMap).toList();
  }

  static dynamic pick(dynamic source, List<String> keys) {
    for (final key in keys) {
      if (source is Map && source.containsKey(key)) {
        return source[key];
      }
    }
    return null;
  }
}
