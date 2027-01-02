package br.com.code_connect.dto;

import java.util.List;

public record PostPageResponse(List<PostResponse> items, int page, int size, boolean hasNext) {
}
