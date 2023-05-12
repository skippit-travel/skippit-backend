package com.tnt.skipper.quartz;

import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;

import java.util.TimeZone;

import static org.quartz.JobBuilder.newJob;
import static org.quartz.TriggerBuilder.newTrigger;

@Configuration
@ConditionalOnExpression("'${skippit.nausys.scheduler.enabled}' == 'true'")
public class NausysSyncCommonsScheduler {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Bean(name = "NausysSyncCommonsScheduler.jobDetail")
    public JobDetail jobDetail() {
        return newJob()
                .ofType(NausysSyncCommonsJob.class)
                .storeDurably()
                .withIdentity(JobKey.jobKey("NausysSyncCommonsScheduler_jobDetail"))
                .withDescription("Nausys sync commons job")
                .build();
    }

    @Bean(name = "NausysSyncCommonsScheduler.trigger")
    public Trigger trigger(@Qualifier("NausysSyncCommonsScheduler.jobDetail") JobDetail job) {
        logger.info("Configuring trigger to fire every monday at 00:00 at server's time zone '{}'",
                TimeZone.getDefault().getDisplayName());

        return newTrigger()
                .forJob(job)
                .withIdentity(TriggerKey.triggerKey("NausysSyncCommonsScheduler_trigger"))
                .withDescription("Nausys sync commons trigger")
//                .withSchedule(
//                        CronScheduleBuilder
//                                .weeklyOnDayAndHourAndMinute(2, 0, 0) //day 2 is monday
//                                .inTimeZone(TimeZone.getDefault())
//                )
				.withSchedule(
					SimpleScheduleBuilder.simpleSchedule()
						.withIntervalInMinutes(10)
						.repeatForever()
				)
                .build();
    }

//    @Bean(name = "NausysSyncCommonsScheduler.scheduler")
//    public Scheduler scheduler(
//            @Qualifier("NausysSyncCommonsScheduler.trigger") Trigger trigger,
//            @Qualifier("NausysSyncCommonsScheduler.jobDetail") JobDetail job,
//            SchedulerFactoryBean factory
//    ) throws SchedulerException {
//        logger.debug("Getting a handle to the Scheduler");
//        Scheduler scheduler = factory.getScheduler();
//        scheduler.deleteJob(job.getKey());
//        scheduler.scheduleJob(job, trigger);
//        logger.debug("Starting Scheduler threads");
//        scheduler.start();
//        return scheduler;
//    }
}
