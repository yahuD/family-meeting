package com.familymeeting.web.model;

import com.familymeeting.web.domain.FmConversation;

import java.util.List;

/**
 * 对话列表响应
 *
 * @author familymeeting
 */
public class ConversationListResponse {

    private List<FmConversation> list;
    private long total;
    private boolean hasMore;

    public List<FmConversation> getList() { return list; }
    public void setList(List<FmConversation> list) { this.list = list; }

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }

    public boolean isHasMore() { return hasMore; }
    public void setHasMore(boolean hasMore) { this.hasMore = hasMore; }
}
