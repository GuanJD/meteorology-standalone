package cn.iocoder.meteorology.download.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * NCEP GFS 气象参数枚举（严格按文档顺序）。
 */
@Getter
public enum NcepAtmosParameter {

    HGT("HGT", "Geopotential Height [gpm]", "位势高度 [gpm]，即气压层的几何高度，单位是公尺（gpm）"),

    DPT("DPT", "Dew Point Temperature [K]", "露点温度，3小时预报，表示地面以上2米处的空气中水蒸气达到饱和时的温度，单位是开尔文（K）。露点温度是描述大气中水蒸气含量的参数，当空气温度降至露点温度时，空气中的水蒸气开始凝结成露水。"),

    TMP("TMP", "Temperature [K]", "温度 [K]，即气温，单位是开尔文（K）"),

    RH("RH", "Relative Humidity [%]", "相对湿度 [%]，表示空气中水汽含量与该温度下饱和水汽含量的百分比（%）"),

    UGRD("UGRD", "U-Component of Wind [m/s]", "风的 U 分量 [m/s]，即东西方向的风速，单位是米每秒（m/s）"),

    VGRD("VGRD", "V-Component of Wind [m/s]", "风的 V 分量 [m/s]，即南北方向的风速，单位是米每秒（m/s）"),

    ABSV("ABSV", "Absolute Vorticity [1/s]", "绝对涡度 [1/s]，描述大气水平旋转运动的强度，单位是每秒每单位（1/s）"),

    O3MR("O3MR", "Ozone Mixing Ratio [kg/kg]", "臭氧混合比 [kg/kg]，表示大气中臭氧的质量比，单位是千克每千克（kg/kg）"),

    PRMSL("PRMSL", "Pressure Reduced to MSL [Pa]", "平均海平面气压，3小时预报，表示将观测到的气压数据通过计算调整到平均海平面的压力值，单位是帕斯卡（Pa）。这种数据通常用于气象分析，以消除地形高度对气压的影响，从而便于不同地点的气压比较。"),

    TCDC("TCDC", "Total Cloud Cover [%]", "总云量 [%]，表示云覆盖天空的百分比，单位是百分比（%）"),

    CLWMR("CLWMR", "Cloud Mixing Ratio [kg/kg]", "云混合比，表示云中液态水或冰晶的质量比，单位是千克每千克（kg/kg）"),

    ICMR("ICMR", "Ice Water Mixing Ratio [kg/kg]", "冰水混合比，表示云中冰晶的质量比，单位是千克每千克（kg/kg）"),

    RWMR("RWMR", "Rain Mixing Ratio [kg/kg]", "雨混合比，表示云中液态水的质量比，单位是千克每千克（kg/kg）"),

    SNMR("SNMR", "Snow Mixing Ratio [kg/kg]", "雪混合比，表示云中雪晶的质量比，单位是千克每千克（kg/kg）"),

    GRLE("GRLE", "Graupel [kg/kg]", "霰，即冰粒，表示大气中冰粒的质量比，单位是千克每千克（kg/kg）"),

    REFD("REFD", "Reflectivity [dB]", "反射率，3小时预报，指的是在特定的混合层级上的雷达反射率，单位是分贝（dB）。反射率是描述雷达波在大气中被目标（如雨滴、雪花、冰雹等）反射回来的强度的物理量。"),

    REFC("REFC", "Composite reflectivity [dB]", "合成反射率，3小时预报，指的是整个大气层的雷达反射率的综合度量，单位是分贝（dB）。合成反射率通常用于表示雷达图像中不同区域的降水强度，是通过对不同高度上的反射率进行综合分析得到的。"),

    SPFH("SPFH", "Specific Humidity [kg/kg]", "比湿，3小时预报，表示空气中水汽的质量比，单位是千克每千克（kg/kg）。比湿是指在给定体积的空气中，水汽的质量与干空气质量的比值，是描述大气湿度的重要参数。"),

    VVEL("VVEL", "Vertical Velocity (Pressure) [Pa/s]", "垂直速度（压力），表示大气垂直运动的速度，单位是帕每秒（Pa/s）"),

    DZDT("DZDT", "Vertical Velocity (Geometric) [m/s]", "垂直速度（几何），表示大气垂直运动的速度，单位是米每秒（m/s）"),

    TSOIL("TSOIL", "Soil Temperature [K]", "土壤温度，3小时预报，表示地下0到0.1米深度处的土壤温度，单位是开尔文（K）。土壤温度是影响植物生长、土壤微生物活动和水分蒸发的重要因素。"),

    SOILW("SOILW", "Volumetric Soil Moisture Content [Fraction]", "体积含水量，3小时预报，表示地下0到0.1米深度处土壤的体积含水量，单位是分数（Fraction）。体积含水量是指土壤中水分体积与土壤总体积的比值，是描述土壤湿度的重要参数。"),

    SOILL("SOILL", "Liquid Volumetric Soil Moisture (non Frozen) [Proportion]", "土壤液态水体积，表示土壤中未冻结的水分体积比例"),

    CNWAT("CNWAT", "Plant Canopy Surface Water [kg/m^2]", "植被冠层地表水，表示植被冠层中的水分量，单位是千克每平方米（kg/m^2）"),

    PRES("PRES", "Pressure [Pa]", "压力，表示大气压力，单位是帕斯卡（Pa）"),

    VIS("VIS", "Visibility [m]", "能见度，3小时预报，表示大气的透明度，单位是米（m）。能见度是指在一定光照条件下，人眼能清晰看到的最远距离，是描述大气条件对视觉观测影响的重要参数。"),

    VRATE("VRATE", "Ventilation Rate [m^2/s]", "通风率，3小时预报，指的是在行星边界层（大气层中靠近地表的一层，受地表影响较大）中空气交换的速率，单位是平方米每秒（m^2/s）。通风率是描述大气扩散能力和污染物扩散速度的一个重要参数。"),

    GUST("GUST", "Wind Speed (Gust) [m/s]", "阵风风速，3小时预报，指的是短时间内风速的突然增加，通常持续时间较短，单位是米每秒（m/s）。阵风风速是描述风的突发性和不稳定性的一个重要参数，对于飞行、航海和工程结构设计等领域具有重要意义。"),

    VWSH("VWSH", "Vertical Speed Shear [1/s]", "垂直速度剪切，表示大气中垂直方向上风速的变化率，单位是每秒每单位（1/s）"),

    SNOD("SNOD", "Snow Depth [m]", "雪深，3小时预报，单位是米（m）。"),

    HINDEX("HINDEX", "Haines Index [Numeric]", "Haines指数，3小时预报，是一个数值指标。"),

    MSLET("MSLET", "(Eta model reduction) [Pa]", "Eta模型约化，3小时预报，单位是帕斯卡（Pa）"),

    WEASD("WEASD", "Water Equivalent of Accumulated Snow Depth [kg/m^2]", "累积雪水当量，3小时预报，单位是千克每平方米（kg/m^2）。"),

    PEVPR("PEVPR", "Potential Evaporation Rate [W/m^2]", "潜在蒸发率，3小时预报，单位是瓦每平方米（W/m^2）。"),

    ICETK("ICETK", "Ice Thickness [m]", "冰厚度，3小时预报，单位是米（m）。"),

    TMAX("TMAX", "Maximum Temperature [K]", "最高温度，0-3小时最大值，单位是开尔文（K）。"),

    TMIN("TMIN", "Minimum Temperature [K]", "最低温度，0-3小时最小值，单位是开尔文（K）。"),

    ICEG("ICEG", "Ice Growth Rate [m/s]", "冰生长率，3小时预报，单位是米每秒（m/s）。"),

    CPOFP("CPOFP", "Percent frozen precipitation [%]", "冻结降水百分比，3小时预报，单位是百分比（%）。"),

    CPRAT("CPRAT", "Convective Precipitation Rate [kg/m^2/s]", "对流降水率，3小时预报，单位是千克每平方米每秒（kg/m^2/s）。"),

    PRATE("PRATE", "Precipitation Rate [kg/m^2/s]", "降水率，3小时预报，单位是千克每平方米每秒（kg/m^2/s）"),

    APCP("APCP", "Total Precipitation [kg/m^2]", "总降水量，0-3小时累积，单位是千克每平方米（kg/m^2）"),

    ACPCP("ACPCP", "Convective Precipitation [kg/m^2]", "对流性降水量 [千克/平方米]"),

    WATR("WATR", "Water Runoff [kg/m^2]", "地表径流量 [千克/平方米]"),

    CSNOW("CSNOW", "Categorical Snow [-]", "降雪量"),

    CICEP("CICEP", "Categorical Ice Pellets [-]", "冰粒量"),

    CFRZR("CFRZR", "Categorical Freezing Rain [-]", "冻雨量"),

    CRAIN("CRAIN", "Categorical Rain [-]", "降雨量"),

    LHTFL("LHTFL", "Latent Heat Net Flux [W/m^2]", "潜热通量，0-3小时平均，单位是瓦每平方米（W/m^2）"),

    SHTFL("SHTFL", "Sensible Heat Net Flux [W/m^2]", "感热通量，0-3小时平均，单位是瓦每平方米（W/m^2）"),

    GFLUX("GFLUX", "Ground Heat Flux [W/m^2]", "地面热通量，0-3小时平均，单位是瓦每平方米（W/m^2）"),

    UFLX("UFLX", "Momentum Flux, U-Component [N/m^2]", "动量通量，U分量，0-3小时平均，单位是牛顿每平方米（N/m^2）"),

    VFLX("VFLX", "Momentum Flux, V-Component [N/m^2]", "动量通量，V分量，0-3小时平均，单位是牛顿每平方米（N/m^2）"),

    SFCR("SFCR", "Surface Roughness [m]", "表面粗糙度，3小时预报，单位是米（m）"),

    FRICV("FRICV", "Frictional Velocity [m/s]", "摩擦速度，3小时预报，单位是米每秒（m/s）"),

    U_GWD("U-GWD", "Zonal Flux of Gravity Wave Stress [N/m^2]", "重力波动量通量，东西分量，0-3小时平均，单位是牛顿每平方米（N/m^2）。"),

    V_GWD("V-GWD", "Meridional Flux of Gravity Wave Stress [N/m^2]", "重力波动量通量，南北分量，0-3小时平均，单位是牛顿每平方米（N/m^2）。"),

    VEG("VEG", "Vegetation [%]", "植被覆盖度，3小时预报，单位是百分比（%）"),

    SOTYP("SOTYP", "Soil Type [-]", "土壤类型，3小时预报"),

    WILT("WILT", "Wilting Point [Fraction]", "凋萎点，3小时预报，单位是比例"),

    FLDCP("FLDCP", "Field Capacity [Fraction]", "土壤田间容量，3小时预报，单位是比例"),

    SUNSD("SUNSD", "Sunshine Duration [s]", "日照时间，3小时预报，单位是秒（s）"),

    LFTX("LFTX", "Surface Lifted Index [K]", "表面抬升指数，3小时预报，单位是开尔文（K）"),

    CAPE("CAPE", "Convective Available Potential Energy [J/kg]", "对流有效位能，3小时预报，单位是焦耳每千克（J/kg）"),

    CIN("CIN", "Convective Inhibition [J/kg]", "对流抑制，3小时预报，单位是焦耳每千克（J/kg）"),

    PWAT("PWAT", "Precipitable Water [kg/m^2]", "可降水水汽，3小时预报，单位是千克每平方米（kg/m^2）"),

    CWAT("CWAT", "Cloud Water [kg/m^2]", "云水，3小时预报，单位是千克每平方米（kg/m^2）"),

    TOZNE("TOZNE", "Total Ozone [DU]", "总臭氧，3小时预报，单位是多布森单位（DU）"),

    LCDC("LCDC", "Low Cloud Cover [%]", "低云量，3小时预报，单位是百分比（%）"),

    MCDC("MCDC", "Medium Cloud Cover [%]", "中云量，3小时预报，单位是百分比（%）"),

    HCDC("HCDC", "High Cloud Cover [%]", "高云量，3小时预报，单位是百分比（%）"),

    CWORK("CWORK", "Cloud Work Function [J/kg]", "云工作函数 [焦耳/千克]，描述大气中云形成过程中能量变化的一个参数，它表征了大气层结对云发展的影响。具体来说，它反映了在一定的大气条件下，形成云所需的能量大小。云工作函数越大，表明在该层结中形成云所需的能量越多，这可能与大气的稳定性和湿度分布有关。单位是焦耳每千克（J/kg），它是气象学中用于分析和预测云和降水发展的一个重要参数。"),

    DSWRF("DSWRF", "Downward Short-Wave Radiation Flux [W/m^2]", "向下短波辐射通量，0-3小时平均，单位是瓦每平方米（W/m^2）。"),

    DLWRF("DLWRF", "Downward Long-Wave Rad. Flux [W/m^2]", "向下长波辐射通量，0-3小时平均，单位是瓦每平方米（W/m^2）"),

    USWRF("USWRF", "Upward Short-Wave Radiation Flux [W/m^2]", "向上短波辐射通量，0-3小时平均，单位是瓦每平方米（W/m^2）"),

    HLCY("HLCY", "Storm Relative Helicity [m^2/s^2]", "风暴相对螺旋度，3小时预报，单位是平方米每秒平方（m^2/s^2）"),

    USTM("USTM", "U-Component Storm Motion [m/s]", "风暴运动矢量，东西分量，3小时预报，单位是米每秒（m/s）"),

    VSTM("VSTM", "V-Component Storm Motion [m/s]", "风暴运动矢量，南北分量，3小时预报，单位是米每秒（m/s）"),

    ICAHT("ICAHT", "Standard Atmosphere Reference Height [m]", "对流层顶标准大气参考高度 [米]，指在标准大气条件下，对流层顶的高度。这个高度通常用来表示大气垂直结构的一个重要层次，对流层顶之上是平流层。在气象学中，对流层顶的高度对于理解大气动力学和热力学过程非常重要。该参数的3小时预报值提供了未来对流层顶高度的变化情况。"),

    _4LFTX("4LFTX", "Best (4 layer) Lifted Index [K]", "最佳（4层）抬升指数 [开尔文]，用于评估大气不稳定性和对流潜力。它通过计算一个假想的气块在四个不同层次上被抬升到自由对流高度时的温度差来确定。这个指数在天气预报中特别有用，因为它可以帮助预测雷暴和其他强对流天气事件的可能性。"),

    POT("POT", "Potential Temperature [K]", "位温（POT）是指在标准大气压（1000 hPa）下，通过绝热过程将空气块冷却或加热到参考压力时所具有的温度。"),

    PLPL("PLPL", "Pressure of level from which parcel was lifted [Pa]", "气块被抬升的起始压力层的压力 [帕斯卡]"),

    LAND("LAND", "Land Cover (0=sea, 1=land) [Proportion]", "地表覆盖度（0=海洋，1=陆地）[比例]"),

    ICEC("ICEC", "Ice Cover [Proportion]", "冰覆盖度 [比例]"),

    ALBDO("ALBDO", "Albedo [%]", "反照率 [%]"),

    ICETMP("ICETMP", "Ice Temperature [K]", "冰温度 [开尔文]"),

    HPBL("HPBL", "Planetary Boundary Layer Height [m]", "行星边界层高度 [米]，行星边界层高度（HPBL）是指地球表面附近的一层大气，其中污染物和热量可以直接与地面交换。这一层的高度对于理解污染物的扩散、城市气候以及大气边界层的动力学非常重要。");

    private final String code;

    private final String enDescription;

    private final String cnDescription;

    NcepAtmosParameter(String code, String enDescription, String cnDescription) {
        this.code = code;
        this.enDescription = enDescription;
        this.cnDescription = cnDescription;
    }

    public static Optional<NcepAtmosParameter> fromCode(String code) {
        return Arrays.stream(values())
                .filter(param -> param.code.equals(code))
                .findFirst();
    }

}
