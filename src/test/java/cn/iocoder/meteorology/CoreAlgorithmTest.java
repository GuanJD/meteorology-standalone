package cn.iocoder.meteorology;

import cn.iocoder.meteorology.analysis.service.WeatherForecastService;
import cn.iocoder.meteorology.download.model.CronInfo;
import cn.iocoder.meteorology.download.util.CronUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * 核心纯算法单元测试（不依赖真实气象文件）。
 */
class CoreAlgorithmTest {

    @Test
    void testCalculateIndex() {
        WeatherForecastService service = new WeatherForecastService("");
        try {
            Assertions.assertEquals(0, service.calculateIndex(0));
            Assertions.assertEquals(120, service.calculateIndex(120));
            Assertions.assertEquals(123, service.calculateIndex(123));
            Assertions.assertEquals(168, service.calculateIndex(500));
        } finally {
            service.shutdown();
        }
    }

    @Test
    void testSpeedToLevel() {
        WeatherForecastService service = new WeatherForecastService("");
        try {
            Assertions.assertEquals(0, service.speedToLevel(0.1));
            Assertions.assertEquals(3, service.speedToLevel(5.0));
            Assertions.assertEquals(8, service.speedToLevel(20.0));
            Assertions.assertEquals(17, service.speedToLevel(60.0));
        } finally {
            service.shutdown();
        }
    }

    @Test
    void testWindDirection() {
        WeatherForecastService service = new WeatherForecastService("");
        try {
            // 北风：v 为负
            Assertions.assertEquals("北风", service.getWindDirection(0, -1));
            // 南风：v 为正
            Assertions.assertEquals("南风", service.getWindDirection(0, 1));
        } finally {
            service.shutdown();
        }
    }

    @Test
    void testRainLevel() {
        WeatherForecastService service = new WeatherForecastService("");
        try {
            Assertions.assertEquals("小雨", service.calculateRainLevel(5.0f, true, false));
            Assertions.assertEquals("中雨", service.calculateRainLevel(20.0f, true, false));
            Assertions.assertEquals("雨夹雪", service.calculateRainLevel(5.0f, true, true));
            Assertions.assertEquals("小雪", service.calculateRainLevel(1.0f, false, true));
            Assertions.assertEquals("", service.calculateRainLevel(0.05f, true, false));
        } finally {
            service.shutdown();
        }
    }

    @Test
    void testGenerateCron() {
        CronInfo cronInfo = new CronInfo();
        cronInfo.setJobType(0);
        cronInfo.setExecFrequency(0);
        cronInfo.setRuleType(0);
        cronInfo.setRuleTime("08:30");
        Assertions.assertEquals("0 30 8 * * ?", CronUtil.generateCron(cronInfo));
        Assertions.assertTrue(CronUtil.isValid(CronUtil.generateCron(cronInfo)));
    }

}
