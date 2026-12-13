package com.onlineexam.vo;

import lombok.Data;

 //交卷返回：服务端批改结果
@Data
public class SubmitExamResponse {

    //得分
    private Integer score;
    //满分（该课程全部题目分值总和）
    private Integer totalScore;
    //答对题数
    private Integer correctCount;
    //答错题数
    private Integer wrongCount;
}
