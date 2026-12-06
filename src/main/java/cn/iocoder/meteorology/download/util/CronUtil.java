package cn.iocoder.meteorology.download.util;

import cn.iocoder.meteorology.download.model.CronInfo;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.quartz.CronExpression;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

/**
 * Cron 表达式工具类（从原 CronUtil 抽取）。
 */
public final class CronUtil {

    private CronUtil() {
    }

    public static boolean isValid(String cronExpression) {
        return CronExpression.isValidExpression(cronExpression);
    }

    public static String getInvalidMessage(String cronExpression) {
        try {
            new CronExpression(cronExpression);
            return null;
        } catch (ParseException pe) {
            return pe.getMessage();
        }
    }

    public static Date getNextExecution(String cronExpression) {
        try {
            CronExpression cron = new CronExpression(cronExpression);
            Date nextTime = cron.getNextValidTimeAfter(new Date());
            if (nextTime == null && isOneTimeExecution(cronExpression)) {
                return cron.getTimeAfter(new Date(0));
            }
            return nextTime;
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid cron expression: " + e.getMessage());
        }
    }

    public static boolean isOneTimeExecution(String cronExpression) {
        try {
            cronExpression = cronExpression.trim().replaceAll("\\s+", " ");
            String[] parts = cronExpression.split(" ");
            if (parts.length != 6 && parts.length != 7) {
                return false;
            }
            if (containsSpecialChars(parts[0]) || containsSpecialChars(parts[1])
                    || containsSpecialChars(parts[2]) || containsSpecialChars(parts[3])
                    || containsSpecialChars(parts[4])) {
                return false;
            }
            if (!parts[5].equals("?") && containsSpecialChars(parts[5])) {
                return false;
            }
            if (parts.length == 7) {
                return !containsSpecialChars(parts[6]);
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean containsSpecialChars(String part) {
        if (part.contains("*") || part.contains(",") || part.contains("-")
                || part.contains("/") || part.contains("#") || part.contains("L")
                || part.contains("W")) {
            return true;
        }
        try {
            Integer.parseInt(part);
            return false;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    /**
     * 根据 CronInfo 生成 Quartz Cron 表达式。
     */
    public static String generateCron(CronInfo cronInfo) {
        if (cronInfo.getJobType() == 0) {
            if (ObjectUtils.isEmpty(cronInfo.getExecFrequency())) {
                throw new IllegalArgumentException("执行频率(0:每日;1:每周;2:每月)不能为空");
            }
            return parseRule(cronInfo);
        } else if (cronInfo.getJobType() == 1) {
            if (ObjectUtils.isEmpty(cronInfo.getDate())) {
                throw new IllegalArgumentException("单次执行日期不能为空");
            }
            StringBuilder sb = new StringBuilder();
            String dateTimeString = cronInfo.getDate();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, formatter);
            sb.append(dateTime.getSecond()).append(" ")
                    .append(dateTime.getMinute()).append(" ")
                    .append(dateTime.getHour()).append(" ")
                    .append(dateTime.getDayOfMonth()).append(" ")
                    .append(dateTime.getMonthValue()).append(" ")
                    .append("? ").append(dateTime.getYear());
            return sb.toString();
        } else {
            return cronInfo.getCron();
        }
    }

    private static String parseRule(CronInfo cronInfo) {
        StringBuilder sb = new StringBuilder();
        if (cronInfo.getExecFrequency() == 0) {
            generateHhMmSs(cronInfo, sb);
            sb.append("* * ?");
        } else if (cronInfo.getExecFrequency() == 1) {
            if (cronInfo.getWeeks() == null || cronInfo.getWeeks().length == 0) {
                throw new IllegalArgumentException("请选择周");
            }
            generateHhMmSs(cronInfo, sb);
            sb.append("? * ").append(splitIntArray(1, cronInfo.getWeeks()));
        } else {
            if (cronInfo.getMonths() == null || cronInfo.getMonths().length == 0) {
                throw new IllegalArgumentException("请选择月份");
            }
            generateHhMmSs(cronInfo, sb);
            if (ObjectUtils.isNotEmpty(cronInfo.getMonthDay())) {
                sb.append(splitIntArray(2, cronInfo.getMonthDay())).append(" ");
            } else {
                sb.append("L ");
            }
            sb.append(splitIntArray(0, cronInfo.getMonths())).append(" ?");
        }
        return sb.toString();
    }

    private static void generateHhMmSs(CronInfo cronInfo, StringBuilder sb) {
        if (StringUtils.isNotBlank(cronInfo.getRuleTime())) {
            sb.append("0 ");
            String[] split = cronInfo.getRuleTime().split(":");
            if (split.length < 2) {
                throw new IllegalArgumentException("指定时间不正确(时:分)");
            }
            try {
                sb.append(Integer.parseInt(split[1])).append(" ");
                sb.append(Integer.parseInt(split[0])).append(" ");
            } catch (Exception e) {
                throw new IllegalArgumentException("指定时间格式不正确");
            }
        } else {
            if (StringUtils.isBlank(cronInfo.getRuleFuc()) && ObjectUtils.isEmpty(cronInfo.getRuleValue())) {
                throw new IllegalArgumentException("间隔单位与间隔数值不能为空(分钟/小时)");
            }
            if ("分钟".equals(cronInfo.getRuleFuc())) {
                if (cronInfo.getRuleValue() < 1 || cronInfo.getRuleValue() > 59) {
                    throw new IllegalArgumentException("间隔数值(分钟)应在1-59之间");
                }
                sb.append("0 ").append("*/").append(cronInfo.getRuleValue()).append(" ").append("* ");
            } else {
                if (cronInfo.getRuleValue() < 1 || cronInfo.getRuleValue() > 23) {
                    throw new IllegalArgumentException("间隔数值(小时)应在1-23之间");
                }
                sb.append("0 ").append("0").append(" ").append("*/").append(cronInfo.getRuleValue()).append(" ");
            }
        }
    }

    private static String splitIntArray(int flag, int[] array) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < array.length; i++) {
            if (flag == 0) {
                if (array[i] < 1 || array[i] > 12) {
                    throw new IllegalArgumentException("月份最小为1月,最大为12月");
                }
            } else if (flag == 1) {
                if (array[i] < 1 || array[i] > 7) {
                    throw new IllegalArgumentException("星期最小为1,最大为7");
                }
            } else {
                if (array[i] < 1 || array[i] > 31) {
                    throw new IllegalArgumentException("日最小为1,最大为31");
                }
            }
            sb.append(array[i]);
            if (i < array.length - 1) {
                sb.append(",");
            }
        }
        return sb.toString();
    }

    /**
     * 执行类型：1:日循环,2:周循环,3:月循环,4:单次,5:自定义（表达式执行）。
     */
    public static String transExecuteType(CronInfo cronInfo) {
        if (Objects.equals(cronInfo.getJobType(), 1)) {
            return "4";
        }
        if (Objects.equals(cronInfo.getJobType(), 2)) {
            return "5";
        }
        if (Objects.equals(cronInfo.getJobType(), 0)) {
            if (Objects.equals(cronInfo.getExecFrequency(), 0)) {
                return "1";
            }
            if (Objects.equals(cronInfo.getExecFrequency(), 1)) {
                return "2";
            }
            if (Objects.equals(cronInfo.getExecFrequency(), 2)) {
                return "3";
            }
        }
        return "0";
    }

    public static String execFrequencyMessage(CronInfo cronInfo) {
        if (cronInfo == null) {
            return "";
        }
        Integer execFrequency = cronInfo.getExecFrequency();
        StringBuilder infoBuilder = new StringBuilder();
        if (cronInfo.getJobType() == 0) {
            switch (execFrequency) {
                case 0:
                    infoBuilder.append("每天");
                    appendRule(infoBuilder, cronInfo);
                    break;
                case 1:
                    infoBuilder.append("每周").append(Arrays.toString(cronInfo.getWeeks()));
                    appendRule(infoBuilder, cronInfo);
                    break;
                case 2:
                    infoBuilder.append("每月").append(Arrays.toString(cronInfo.getMonths()));
                    appendRule(infoBuilder, cronInfo);
                    break;
                default:
                    break;
            }
        } else if (cronInfo.getJobType() == 1) {
            infoBuilder.append(cronInfo.getDate());
        } else {
            infoBuilder.append(cronInfo.getCron());
        }
        return infoBuilder.toString();
    }

    private static void appendRule(StringBuilder infoBuilder, CronInfo cronInfo) {
        if (cronInfo.getRuleType() == 0) {
            infoBuilder.append("指定时间").append(cronInfo.getRuleTime());
        } else {
            infoBuilder.append("每").append(cronInfo.getRuleValue()).append(cronInfo.getRuleFuc());
        }
    }

}
