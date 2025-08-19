package ro.***REMOVED***.alinmiron.application;

/**
 * Value object for student statistics.
 */
public class StudentStatistics {
    private final int totalStudents;
    private final double averageGrade;
    private final double minGrade;
    private final double maxGrade;
    private final int honorStudentsCount;
    private final int passingStudentsCount;
    private final int failingStudentsCount;
    private final double averageAge;

    public StudentStatistics(int totalStudents, double averageGrade, double minGrade,
            double maxGrade, int honorStudentsCount, int passingStudentsCount,
            int failingStudentsCount, double averageAge) {
        this.totalStudents = totalStudents;
        this.averageGrade = averageGrade;
        this.minGrade = minGrade;
        this.maxGrade = maxGrade;
        this.honorStudentsCount = honorStudentsCount;
        this.passingStudentsCount = passingStudentsCount;
        this.failingStudentsCount = failingStudentsCount;
        this.averageAge = averageAge;
    }

    // Getters
    public int getTotalStudents() {
        return totalStudents;
    }

    public double getAverageGrade() {
        return averageGrade;
    }

    public double getMinGrade() {
        return minGrade;
    }

    public double getMaxGrade() {
        return maxGrade;
    }

    public int getHonorStudentsCount() {
        return honorStudentsCount;
    }

    public int getPassingStudentsCount() {
        return passingStudentsCount;
    }

    public int getFailingStudentsCount() {
        return failingStudentsCount;
    }

    public double getAverageAge() {
        return averageAge;
    }

    public double getHonorPercentage() {
        return totalStudents > 0 ? (double) honorStudentsCount / totalStudents * 100 : 0.0;
    }

    public double getPassingPercentage() {
        return totalStudents > 0 ? (double) passingStudentsCount / totalStudents * 100 : 0.0;
    }

    @Override
    public String toString() {
        return String.format(
                "StudentStatistics{total=%d, avgGrade=%.2f (%.1f-%.1f), avgAge=%.1f, honor=%d(%.1f%%), passing=%d(%.1f%%), failing=%d}",
                totalStudents, averageGrade, minGrade, maxGrade, averageAge,
                honorStudentsCount, getHonorPercentage(),
                passingStudentsCount, getPassingPercentage(),
                failingStudentsCount);
    }
}