class TodoCategory {
  final String id;
  final String name;
  final String color;
  final String icon;

  TodoCategory({
    required this.id,
    required this.name,
    required this.color,
    required this.icon,
  });

  factory TodoCategory.fromJson(Map<String, dynamic> json) {
    return TodoCategory(
      id: json['id'] as String,
      name: json['name'] as String,
      color: json['color'] as String,
      icon: json['icon'] as String,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'name': name,
      'color': color,
      'icon': icon,
    };
  }
}
