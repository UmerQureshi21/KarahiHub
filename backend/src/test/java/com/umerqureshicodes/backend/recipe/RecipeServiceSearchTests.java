package com.umerqureshicodes.backend.recipe;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.umerqureshicodes.backend.auth.AppUserRepository;
import com.umerqureshicodes.backend.s3.S3Service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

class RecipeServiceSearchTests {

    @Test
    void search_page_size_is_capped() {
        RecipeRepository recipes = mock(RecipeRepository.class);
        RecipeService service =
                new RecipeService(
                        recipes,
                        mock(AppUserRepository.class),
                        mock(CategoryRepository.class),
                        mock(S3Service.class));
        when(recipes.searchAndFilter(
                        any(),
                        any(),
                        anyInt(),
                        anyInt(),
                        anyInt(),
                        anyInt(),
                        anyDouble(),
                        anyDouble(),
                        anyInt(),
                        anyInt(),
                        any()))
                .thenReturn(Page.empty());
        SearchFilterRequest huge =
                new SearchFilterRequest(
                        "",
                        List.of(RecipeCategory.MAIN_COURSE),
                        0,
                        999,
                        0,
                        999,
                        0,
                        5,
                        1,
                        99,
                        SortBy.RATING,
                        false,
                        -3,
                        1_000_000);

        service.searchAndFilter(huge);

        ArgumentCaptor<Pageable> page = ArgumentCaptor.forClass(Pageable.class);
        verify(recipes)
                .searchAndFilter(
                        any(),
                        any(),
                        anyInt(),
                        anyInt(),
                        anyInt(),
                        anyInt(),
                        anyDouble(),
                        anyDouble(),
                        anyInt(),
                        anyInt(),
                        page.capture());
        assertThat(page.getValue().getPageSize()).isEqualTo(RecipeService.MAX_PAGE_SIZE);
        assertThat(page.getValue().getPageNumber()).isZero();
    }
}
