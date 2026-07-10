import 'dart:convert';
import 'dart:io';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:path_provider/path_provider.dart';
import '../models/todo_task.dart';

class StorageService {
  static const String _tasksKey = 'todo_tasks';
  late SharedPreferences _prefs;
  static const int _maxBackups = 5;

  // Initialize SharedPreferences
  Future<void> init() async {
    _prefs = await SharedPreferences.getInstance();
  }

  // Save all tasks to local storage
  Future<void> saveTasks(List<TodoTask> tasks) async {
    try {
      final jsonList = tasks.map((task) => jsonEncode(task.toJson())).toList();
      await _prefs.setStringList(_tasksKey, jsonList);
    } catch (e) {
      throw Exception('Failed to save tasks: $e');
    }
  }

  // Load all tasks from local storage
  Future<List<TodoTask>> loadTasks() async {
    try {
      final jsonList = _prefs.getStringList(_tasksKey) ?? [];
      return jsonList
          .map((json) => TodoTask.fromJson(jsonDecode(json)))
          .toList();
    } catch (e) {
      throw Exception('Failed to load tasks: $e');
    }
  }

  // Get a single task by ID
  Future<TodoTask?> getTask(String id) async {
    try {
      final tasks = await loadTasks();
      return tasks.firstWhere((task) => task.id == id);
    } catch (e) {
      return null;
    }
  }

  // Add a single task
  Future<void> addTask(TodoTask task) async {
    try {
      final tasks = await loadTasks();
      tasks.add(task);
      await saveTasks(tasks);
    } catch (e) {
      throw Exception('Failed to add task: $e');
    }
  }

  // Update a single task
  Future<void> updateTask(TodoTask task) async {
    try {
      final tasks = await loadTasks();
      final index = tasks.indexWhere((t) => t.id == task.id);
      if (index != -1) {
        tasks[index] = task;
        await saveTasks(tasks);
      }
    } catch (e) {
      throw Exception('Failed to update task: $e');
    }
  }

  // Delete a single task
  Future<void> deleteTask(String id) async {
    try {
      final tasks = await loadTasks();
      tasks.removeWhere((task) => task.id == id);
      await saveTasks(tasks);
    } catch (e) {
      throw Exception('Failed to delete task: $e');
    }
  }

  // Clear all tasks
  Future<void> clearAllTasks() async {
    try {
      await _prefs.remove(_tasksKey);
    } catch (e) {
      throw Exception('Failed to clear tasks: $e');
    }
  }

  // Get storage statistics
  Future<Map<String, dynamic>> getStorageStats() async {
    try {
      final tasks = await loadTasks();
      final completedCount = tasks.where((t) => t.isCompleted).length;
      final totalSize = _prefs.getString(_tasksKey)?.length ?? 0;

      return {
        'totalTasks': tasks.length,
        'completedTasks': completedCount,
        'pendingTasks': tasks.length - completedCount,
        'storageSize': totalSize,
      };
    } catch (e) {
      throw Exception('Failed to get storage stats: $e');
    }
  }

  // Create automatic backup
  Future<File?> createBackup() async {
    try {
      final tasks = await loadTasks();
      final backupData = {
        'version': '1.0.0',
        'timestamp': DateTime.now().toIso8601String(),
        'taskCount': tasks.length,
        'tasks': tasks.map((t) => t.toJson()).toList(),
      };

      final backupDir = await _getBackupDirectory();
      final timestamp = DateTime.now().millisecondsSinceEpoch;
      final backupFile = File('${backupDir.path}/backup_$timestamp.json');

      await backupFile.writeAsString(jsonEncode(backupData));
      await _cleanOldBackups(backupDir);

      return backupFile;
    } catch (e) {
      throw Exception('Failed to create backup: $e');
    }
  }

  // Restore from backup
  Future<void> restoreFromBackup(File backupFile) async {
    try {
      final content = await backupFile.readAsString();
      final backupData = jsonDecode(content) as Map<String, dynamic>;
      final tasksJson = backupData['tasks'] as List<dynamic>;
      final tasks = tasksJson
          .map((t) => TodoTask.fromJson(t as Map<String, dynamic>))
          .toList();

      await saveTasks(tasks);
    } catch (e) {
      throw Exception('Failed to restore backup: $e');
    }
  }

  // Get list of backups
  Future<List<File>> getBackupList() async {
    try {
      final backupDir = await _getBackupDirectory();
      if (!backupDir.existsSync()) {
        return [];
      }

      final backups = backupDir
          .listSync()
          .whereType<File>()
          .where((f) => f.path.endsWith('.json'))
          .toList();

      backups.sort((a, b) => b.statSync().modified.compareTo(a.statSync().modified));
      return backups;
    } catch (e) {
      throw Exception('Failed to get backup list: $e');
    }
  }

  // Private helper to get backup directory
  Future<Directory> _getBackupDirectory() async {
    final appDir = await getApplicationDocumentsDirectory();
    final backupDir = Directory('${appDir.path}/backups');
    if (!backupDir.existsSync()) {
      backupDir.createSync(recursive: true);
    }
    return backupDir;
  }

  // Private helper to clean old backups
  Future<void> _cleanOldBackups(Directory backupDir) async {
    try {
      final backups = backupDir
          .listSync()
          .whereType<File>()
          .where((f) => f.path.endsWith('.json'))
          .toList();

      backups.sort((a, b) => b.statSync().modified.compareTo(a.statSync().modified));

      if (backups.length > _maxBackups) {
        for (int i = _maxBackups; i < backups.length; i++) {
          await backups[i].delete();
        }
      }
    } catch (e) {
      // Silently fail backup cleanup
    }
  }
}
