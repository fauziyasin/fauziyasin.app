import 'dart:convert';
import 'dart:io';
import 'package:flutter/services.dart';
import 'package:path_provider/path_provider.dart';
import 'package:share_plus/share_plus.dart';
import '../models/todo_task.dart';

class ImportExportService {
  // Export tasks to JSON file
  Future<File?> exportTasksToJson(List<TodoTask> tasks) async {
    try {
      final exportData = {
        'version': '1.0.0',
        'exportDate': DateTime.now().toIso8601String(),
        'taskCount': tasks.length,
        'tasks': tasks.map((t) => t.toJson()).toList(),
      };

      final jsonString = jsonEncode(exportData);
      final fileName = 'todo_tasks_${DateTime.now().millisecondsSinceEpoch}.json';
      final file = await _getSaveFile(fileName);

      await file.writeAsString(jsonString);
      return file;
    } catch (e) {
      throw Exception('Failed to export tasks: $e');
    }
  }

  // Export tasks to CSV format
  Future<File?> exportTasksToCsv(List<TodoTask> tasks) async {
    try {
      final buffer = StringBuffer();

      // Add header
      buffer.writeln(
          'ID,Title,Description,Due Date,Priority,Category,Completed,Created,Updated');

      // Add tasks
      for (final task in tasks) {
        buffer.writeln(
            '"${task.id}","${task.title}","${task.description}","${task.dueDate}","${task.priority.name}","${task.category.name}",${task.isCompleted},"${task.createdAt}","${task.updatedAt}"');
      }

      final fileName = 'todo_tasks_${DateTime.now().millisecondsSinceEpoch}.csv';
      final file = await _getSaveFile(fileName);

      await file.writeAsString(buffer.toString());
      return file;
    } catch (e) {
      throw Exception('Failed to export to CSV: $e');
    }
  }

  // Import tasks from JSON file
  Future<List<TodoTask>> importTasksFromJson(String jsonContent) async {
    try {
      final data = jsonDecode(jsonContent) as Map<String, dynamic>;

      if (!data.containsKey('tasks')) {
        throw Exception('Invalid JSON format: missing tasks array');
      }

      final tasksJson = data['tasks'] as List<dynamic>;
      final tasks = tasksJson
          .map((t) => TodoTask.fromJson(t as Map<String, dynamic>))
          .toList();

      return tasks;
    } catch (e) {
      throw Exception('Failed to import tasks: $e');
    }
  }

  // Import tasks from CSV file
  Future<List<TodoTask>> importTasksFromCsv(String csvContent) async {
    try {
      final lines = csvContent.split('\n');
      final tasks = <TodoTask>[];

      // Skip header
      for (int i = 1; i < lines.length; i++) {
        if (lines[i].isEmpty) continue;

        final values = _parseCsvLine(lines[i]);
        if (values.length < 9) continue;

        try {
          final task = TodoTask(
            id: values[0],
            title: values[1],
            description: values[2],
            dueDate: DateTime.parse(values[3]),
            priority: TaskPriority.values.byName(values[4]),
            category: TaskCategory.values.byName(values[5]),
            isCompleted: values[6].toLowerCase() == 'true',
            createdAt: DateTime.parse(values[7]),
            updatedAt: DateTime.parse(values[8]),
          );
          tasks.add(task);
        } catch (e) {
          // Skip invalid rows
          continue;
        }
      }

      return tasks;
    } catch (e) {
      throw Exception('Failed to import from CSV: $e');
    }
  }

  // Share tasks via system share dialog
  Future<void> shareTasksAsJson(List<TodoTask> tasks) async {
    try {
      final exportData = {
        'version': '1.0.0',
        'exportDate': DateTime.now().toIso8601String(),
        'taskCount': tasks.length,
        'tasks': tasks.map((t) => t.toJson()).toList(),
      };

      final jsonString = jsonEncode(exportData);
      await Share.share(jsonString, subject: 'My TODO Tasks');
    } catch (e) {
      throw Exception('Failed to share tasks: $e');
    }
  }

  // Share tasks as text
  Future<void> shareTasksAsText(List<TodoTask> tasks) async {
    try {
      final buffer = StringBuffer();
      buffer.writeln('=== MY TODO TASKS ===');
      buffer.writeln('Generated: ${DateTime.now()}');
      buffer.writeln('Total Tasks: ${tasks.length}');
      buffer.writeln('');

      for (final task in tasks) {
        buffer.writeln('📌 ${task.title}');
        buffer.writeln('   Description: ${task.description}');
        buffer.writeln('   Due: ${task.formatDueDate()}');
        buffer.writeln('   Priority: ${task.priority.name}');
        buffer.writeln('   Category: ${task.category.name}');
        buffer.writeln('   Status: ${task.isCompleted ? "✓ Completed" : "⏳ Pending"}');
        buffer.writeln('');
      }

      await Share.share(buffer.toString(), subject: 'My TODO Tasks');
    } catch (e) {
      throw Exception('Failed to share tasks as text: $e');
    }
  }

  // Validate JSON file
  Future<bool> validateJsonFile(String jsonContent) async {
    try {
      final data = jsonDecode(jsonContent) as Map<String, dynamic>;
      return data.containsKey('tasks') && data['tasks'] is List;
    } catch (e) {
      return false;
    }
  }

  // Get import summary
  Future<Map<String, dynamic>> getImportSummary(List<TodoTask> importedTasks) async {
    return {
      'totalTasks': importedTasks.length,
      'completedTasks': importedTasks.where((t) => t.isCompleted).length,
      'pendingTasks': importedTasks.where((t) => !t.isCompleted).length,
      'categories': _groupByCategory(importedTasks),
      'priorities': _groupByPriority(importedTasks),
    };
  }

  // Private helper to parse CSV line
  List<String> _parseCsvLine(String line) {
    final values = <String>[];
    var current = '';
    var inQuotes = false;

    for (var i = 0; i < line.length; i++) {
      final char = line[i];

      if (char == '"') {
        inQuotes = !inQuotes;
      } else if (char == ',' && !inQuotes) {
        values.add(current.trim());
        current = '';
      } else {
        current += char;
      }
    }

    values.add(current.trim());
    return values;
  }

  // Private helper to get save file path
  Future<File> _getSaveFile(String fileName) async {
    final appDir = await getApplicationDocumentsDirectory();
    return File('${appDir.path}/$fileName');
  }

  // Private helper to group by category
  Map<String, int> _groupByCategory(List<TodoTask> tasks) {
    final categories = <String, int>{};
    for (final task in tasks) {
      final categoryName = task.category.name;
      categories[categoryName] = (categories[categoryName] ?? 0) + 1;
    }
    return categories;
  }

  // Private helper to group by priority
  Map<String, int> _groupByPriority(List<TodoTask> tasks) {
    final priorities = <String, int>{};
    for (final task in tasks) {
      final priorityName = task.priority.name;
      priorities[priorityName] = (priorities[priorityName] ?? 0) + 1;
    }
    return priorities;
  }
}
