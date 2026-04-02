package com.cet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("audio_resource")
public class AudioResource {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long packId;
    private String audioCode;
    private String filePath;
    private Integer durationSec;
}
