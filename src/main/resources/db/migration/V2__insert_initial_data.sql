-- Insert default roles and initial data

-- Exercise Categories
INSERT INTO exercise_categories (id, name, description) VALUES
    (gen_random_uuid(), 'Strength', 'Exercises focused on building muscle strength'),
    (gen_random_uuid(), 'Cardio', 'Cardiovascular exercises'),
    (gen_random_uuid(), 'Flexibility', 'Stretching and flexibility exercises'),
    (gen_random_uuid(), 'Balance', 'Balance and stability exercises'),
    (gen_random_uuid(), 'Sports', 'Sport-specific exercises');

-- Muscle Groups
INSERT INTO muscle_groups (id, name, description) VALUES
    (gen_random_uuid(), 'Chest', 'Pectoral muscles'),
    (gen_random_uuid(), 'Back', 'Back muscles including lats, rhomboids, and traps'),
    (gen_random_uuid(), 'Shoulders', 'Deltoid muscles'),
    (gen_random_uuid(), 'Arms', 'Biceps and triceps'),
    (gen_random_uuid(), 'Legs', 'Quadriceps, hamstrings, glutes, and calves'),
    (gen_random_uuid(), 'Core', 'Abdominal and core muscles'),
    (gen_random_uuid(), 'Cardio', 'Cardiovascular system'),
    (gen_random_uuid(), 'Full Body', 'Multiple muscle groups');

-- Equipment Types
INSERT INTO equipment_types (id, name, description) VALUES
    (gen_random_uuid(), 'Bodyweight', 'No equipment required'),
    (gen_random_uuid(), 'Dumbbells', 'Dumbbell exercises'),
    (gen_random_uuid(), 'Barbell', 'Barbell exercises'),
    (gen_random_uuid(), 'Machine', 'Gym machine exercises'),
    (gen_random_uuid(), 'Cable', 'Cable machine exercises'),
    (gen_random_uuid(), 'Resistance Bands', 'Resistance band exercises'),
    (gen_random_uuid(), 'Kettlebells', 'Kettlebell exercises'),
    (gen_random_uuid(), 'Cardio Machine', 'Treadmill, bike, rower, etc.');

-- Metric Types
INSERT INTO metric_types (id, name, unit, category) VALUES
    (gen_random_uuid(), 'Body Weight', 'kg', 'Body Composition'),
    (gen_random_uuid(), 'Body Fat Percentage', '%', 'Body Composition'),
    (gen_random_uuid(), 'Muscle Mass', 'kg', 'Body Composition'),
    (gen_random_uuid(), 'Resting Heart Rate', 'bpm', 'Cardiovascular'),
    (gen_random_uuid(), 'VO2 Max', 'ml/kg/min', 'Cardiovascular'),
    (gen_random_uuid(), 'Blood Pressure Systolic', 'mmHg', 'Health'),
    (gen_random_uuid(), 'Blood Pressure Diastolic', 'mmHg', 'Health');

-- Event Types
INSERT INTO event_types (id, name, description) VALUES
    (gen_random_uuid(), 'User Action', 'User interaction events'),
    (gen_random_uuid(), 'Workout Event', 'Workout-related events'),
    (gen_random_uuid(), 'Goal Event', 'Goal-related events'),
    (gen_random_uuid(), 'System Event', 'System-level events');

-- Notification Templates
INSERT INTO notification_templates (id, name, title_template, body_template, notification_type) VALUES
    (gen_random_uuid(), 'Workout Reminder', 'Time for your workout!', 'Don''t forget your scheduled workout today.', 'WORKOUT_REMINDER'),
    (gen_random_uuid(), 'Goal Achievement', 'Goal Achieved!', 'Congratulations! You''ve achieved your goal: {{goal_name}}', 'GOAL_ACHIEVEMENT'),
    (gen_random_uuid(), 'Streak Update', 'Keep it up!', 'You''re on a {{streak_count}} day streak!', 'STREAK_UPDATE');


