package com.dashfly.core.domain;

import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

public class NoticeContentBlock extends BaseContentBlock {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id")
    private NoticeBoard noticeBoard;

    public void setBoard(NoticeBoard noticeBoard) {
        this.noticeBoard = noticeBoard;
    }
}
