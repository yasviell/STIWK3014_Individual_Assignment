import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;

public class UniversityRegistrationSystem {

    public static void main(String[] args) {
        String[] availableCourses = {
                "STIWK3014", "STIW2024", "STIA1123",
                "STID3014", "STIJ3074", "STIN1013", "STIW3054"
        };

        System.out.println("TASK 1: CONCURRENT LIST (CopyOnWriteArrayList)");
        CopyOnWriteArrayList<String> registrationList = new CopyOnWriteArrayList<>();

        for (int i = 0; i < 55; i++) {
            String course = (i % 4 == 0) ? "STIWK3014" : availableCourses[i % availableCourses.length];
            registrationList.add(course);
        }

        System.out.println("All Registration Records:");
        for (int i = 0; i < registrationList.size(); i++) {
            System.out.println("  Record #" + i + ": " + registrationList.get(i));
        }

        System.out.println("Total Registration Requests: " + registrationList.size());

        String targetCourse = "STIWK3014";
        System.out.println("Does course " + targetCourse + " exist? " + registrationList.contains(targetCourse));
        System.out.println("Registration record at index 10: " + registrationList.get(10));
        System.out.println();

        System.out.println("TASK 2: CONCURRENT SET");
        Set<String> courseSet = ConcurrentHashMap.newKeySet();

        for (String code : availableCourses) {
            courseSet.add(code);
        }

        boolean dup1 = courseSet.add("STIWK3014");
        boolean dup2 = courseSet.add("STIW2024");
        System.out.println("Attempted to add duplicate STIWK3014 (added?): " + dup1);
        System.out.println("Attempted to add duplicate STIW2024 (added?): " + dup2);

        System.out.println("Unique Course Codes (" + courseSet.size() + "): " + courseSet);
        System.out.println("Does STID3014 exist in Set? " + courseSet.contains("STID3014"));

        boolean removed = courseSet.remove("STIN1013");
        System.out.println("Removed STIN1013? " + removed);
        System.out.println("Updated Course Codes (" + courseSet.size() + "): " + courseSet);
        System.out.println();

        System.out.println("TASK 3: CONCURRENT MAP (ConcurrentHashMap)");
        ConcurrentHashMap<String, String> studentRegistrations = new ConcurrentHashMap<>();

        for (int i = 1; i <= 55; i++) {
            String studentId = String.valueOf(290000 + i);
            String course = (i % 3 == 0) ? "STIWK3014" : availableCourses[i % availableCourses.length];
            studentRegistrations.put(studentId, course);
        }

        String lookupId = "290010";
        System.out.println("Course registered by Student " + lookupId + ": " + studentRegistrations.get(lookupId));

        studentRegistrations.replace(lookupId, "STIW3054");
        System.out.println("Updated course for Student " + lookupId + ": " + studentRegistrations.get(lookupId));

        String checkId = "290025";
        System.out.println("Does Student ID " + checkId + " exist? " + studentRegistrations.containsKey(checkId));

        String dropId = "290055";
        String droppedCourse = studentRegistrations.remove(dropId);
        System.out.println("Removed Student " + dropId + " (was registered in " + droppedCourse + ")");

        System.out.println("All Active Student Registrations (Total: " + studentRegistrations.size() + "):");
        for (Map.Entry<String, String> entry : studentRegistrations.entrySet()) {
            System.out.println("  Student ID: " + entry.getKey() + " -> Course: " + entry.getValue());
        }
        System.out.println();

        System.out.println("TASK 4: CONCURRENT QUEUE (ConcurrentLinkedQueue)");
        ConcurrentLinkedQueue<String> requestQueue = new ConcurrentLinkedQueue<>();

        requestQueue.offer("REQ-01 | Student 290001 -> ADD STIWK3014");
        requestQueue.offer("REQ-02 | Student 290002 -> ADD STIW2024");
        requestQueue.offer("REQ-03 | Student 290003 -> DROP STIA1123");
        requestQueue.offer("REQ-04 | Student 290004 -> ADD STID3014");
        requestQueue.offer("REQ-05 | Student 290005 -> UPDATE STIJ3074");
        requestQueue.offer("REQ-06 | Student 290006 -> ADD STIWK3014");

        System.out.println("First request waiting in queue (peek): " + requestQueue.peek());

        System.out.println("Processing registration queue...");
        while (!requestQueue.isEmpty()) {
            String currentRequest = requestQueue.poll();
            System.out.println("  Processed -> " + currentRequest);
        }
        System.out.println("Queue empty? " + requestQueue.isEmpty());
        System.out.println();

        System.out.println("TASK 5: PARALLEL STREAM ANALYSIS");

        Set<String> activeCourses = new HashSet<>(studentRegistrations.values());
        ConcurrentHashMap<String, Long> courseCounts = new ConcurrentHashMap<>();

        System.out.println("Counting enrollments per course using parallel streams:");
        activeCourses.parallelStream().forEach(course -> {
            long studentCount = studentRegistrations.values()
                    .parallelStream()
                    .filter(registered -> registered.equals(course))
                    .count();

            courseCounts.put(course, studentCount);

            System.out.println("  Course: " + course
                    + " | Registered Students: " + studentCount
                    + " | Thread: " + Thread.currentThread().getName());
        });

        String mostPopularCourse = null;
        long highestCount = 0;

        for (Map.Entry<String, Long> entry : courseCounts.entrySet()) {
            if (entry.getValue() > highestCount) {
                highestCount = entry.getValue();
                mostPopularCourse = entry.getKey();
            }
        }

        System.out.println("Most Popular Course: " + mostPopularCourse + " (" + highestCount + " students)");
    }
}