package cn.iocoder.meteorology.download.model.excel;

import cn.hutool.core.annotation.Alias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 参数模板 - Regions 页。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Region {

    @Alias("名称")
    private String name;

    @Alias("位置")
    private String parameterValue;

}
