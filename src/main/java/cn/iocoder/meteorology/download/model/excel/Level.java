package cn.iocoder.meteorology.download.model.excel;

import cn.hutool.core.annotation.Alias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 参数模板 - Levels 页。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Level {

    @Alias("名称")
    private String name;

    @Alias("描述")
    private String description;

    @Alias("备注")
    private String remark;

}
