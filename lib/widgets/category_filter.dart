import 'package:flutter/material.dart';
import '../models/todo_task.dart';

class CategoryFilter extends StatelessWidget {
  final List<TaskCategory> selectedCategories;
  final Function(List<TaskCategory>) onCategoryChanged;

  const CategoryFilter({
    Key? key,
    required this.selectedCategories,
    required this.onCategoryChanged,
  }) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return SingleChildScrollView(
      scrollDirection: Axis.horizontal,
      child: Row(
        children: [
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 8.0),
            child: FilterChip(
              label: const Text('All'),
              selected: selectedCategories.length == TaskCategory.values.length,
              onSelected: (_) {
                if (selectedCategories.length == TaskCategory.values.length) {
                  onCategoryChanged([]);
                } else {
                  onCategoryChanged(TaskCategory.values.toList());
                }
              },
            ),
          ),
          ...TaskCategory.values.map((category) {
            return Padding(
              padding: const EdgeInsets.symmetric(horizontal: 4.0),
              child: FilterChip(
                label: Text(category.name),
                selected: selectedCategories.contains(category),
                onSelected: (selected) {
                  final newCategories = List<TaskCategory>.from(selectedCategories);
                  if (selected) {
                    newCategories.add(category);
                  } else {
                    newCategories.remove(category);
                  }
                  onCategoryChanged(newCategories);
                },
              ),
            );
          }),
        ],
      ),
    );
  }
}
