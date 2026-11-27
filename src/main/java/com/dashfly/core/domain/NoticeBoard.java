package com.dashfly.core.domain;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

public class NoticeBoard extends BaseBoard  {
    @OneToMany(mappedBy = "board", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<NoticeContentBlock> noticeContentBlocks = new ArrayList<>();

    public void addContentBlock(NoticeContentBlock block) {
        noticeContentBlocks.add(block);
        block.setBoard(this);
    }
}
