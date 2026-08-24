package com.wangyufeng.wechatshop.common.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PageDataTest {

    @Test
    void keepsAnImmutableItemsSnapshot() {
        List<String> source = new ArrayList<>(List.of("first"));
        PageData<String> page = new PageData<>(source, 1, 1, 20);

        source.add("second");

        assertThat(page.items()).containsExactly("first");
    }

    @Test
    void rejectsInvalidPagination() {
        assertThatThrownBy(() -> new PageData<>(List.of(), -1, 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
