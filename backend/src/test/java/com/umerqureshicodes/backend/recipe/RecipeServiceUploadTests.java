package com.umerqureshicodes.backend.recipe;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.umerqureshicodes.backend.auth.AppUser;
import com.umerqureshicodes.backend.auth.AppUserRepository;
import com.umerqureshicodes.backend.exceptions.GeneralException;
import com.umerqureshicodes.backend.s3.S3Service;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

// A recipe can't carry more than MAX_IMAGES_PER_RECIPE images, and nothing is uploaded if it does.
class RecipeServiceUploadTests {

    @Test
    void too_many_images_raises_before_any_upload() {
        AppUserRepository users = mock(AppUserRepository.class);
        CategoryRepository categories = mock(CategoryRepository.class);
        S3Service s3 = mock(S3Service.class);
        RecipeService service =
                new RecipeService(mock(RecipeRepository.class), users, categories, s3);
        AppUser user = new AppUser("cook@example.com", "Cook", "hash");
        when(users.findByEmail("cook@example.com")).thenReturn(Optional.of(user));
        when(categories.findById(RecipeCategory.MAIN_COURSE))
                .thenReturn(
                        Optional.of(new Category(RecipeCategory.MAIN_COURSE, new ArrayList<>())));
        RecipeRequest request =
                new RecipeRequest(
                        "Karahi",
                        "Tasty",
                        List.of(new IngredientRequest("Chicken", "1", "kg")),
                        List.of("Cook it"),
                        10,
                        30,
                        4,
                        List.of(RecipeCategory.MAIN_COURSE));
        List<MultipartFile> images =
                Collections.nCopies(
                        RecipeService.MAX_IMAGES_PER_RECIPE + 1,
                        new MockMultipartFile("images", new byte[] {1}));

        assertThatThrownBy(() -> service.saveRecipe(request, images, user))
                .isInstanceOf(GeneralException.class);
        verify(s3, never()).uploadFile(any());
    }
}
