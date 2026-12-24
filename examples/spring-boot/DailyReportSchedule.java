//JAVA 17+
//DEPS org.springframework.boot:spring-boot-autoconfigure:3.5.16

package example.reports;

import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

// At 00:05 in Kolkata, print the previous calendar date for the daily report.
// Run: jbang DailyReportSchedule.java '--reports.cron=0 5 0 * * *'
// Try it every second: jbang DailyReportSchedule.java '--reports.cron=* * * * * *'
// Omit reports.cron or set it to "-" to disable the job.
@SpringBootApplication(proxyBeanMethods = false)
@EnableScheduling
public class DailyReportSchedule {
    private static final String REPORT_ZONE = "Asia/Kolkata";

    @Scheduled(cron = "${reports.cron:-}", zone = REPORT_ZONE)
    public void reportPreviousDay() {
        LocalDate reportDate = LocalDate.now(ZoneId.of(REPORT_ZONE)).minusDays(1);
        System.out.println("Daily report date: " + reportDate);
    }

    public static void main(String[] args) {
        SpringApplication.run(DailyReportSchedule.class, args);
    }
}
