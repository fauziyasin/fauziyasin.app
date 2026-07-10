class AppConstants {
  // App info
  static const String appName = 'My TODO App';
  static const String appVersion = '1.0.0';

  // Storage keys
  static const String tasksStorageKey = 'todo_tasks';
  static const String themePreferenceKey = 'theme_preference';
  static const String notificationsEnabledKey = 'notifications_enabled';

  // Animation durations
  static const Duration shortAnimationDuration = Duration(milliseconds: 200);
  static const Duration mediumAnimationDuration = Duration(milliseconds: 500);
  static const Duration longAnimationDuration = Duration(milliseconds: 1000);

  // Task limits
  static const int maxTaskTitle = 100;
  static const int maxTaskDescription = 500;
  static const int maxBackups = 5;

  // Empty state messages
  static const String emptyTasksMessage = 'No tasks yet!';
  static const String emptyTasksSubtitle = 'Create your first task to get started';

  // Error messages
  static const String genericErrorMessage = 'Something went wrong';
  static const String taskDeletionError = 'Failed to delete task';
  static const String taskCreationError = 'Failed to create task';
  static const String importError = 'Failed to import tasks';
  static const String exportError = 'Failed to export tasks';
}
