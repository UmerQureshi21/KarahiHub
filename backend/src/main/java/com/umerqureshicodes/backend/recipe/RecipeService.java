package com.umerqureshicodes.backend.recipe;

import com.umerqureshicodes.backend.auth.AppUser;
import com.umerqureshicodes.backend.auth.AppUserRepository;
import com.umerqureshicodes.backend.exceptions.GeneralException;
import com.umerqureshicodes.backend.s3.S3Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class RecipeService {

    // Caps storage cost per recipe (each file is also capped at 5MB in application.properties)
    static final int MAX_IMAGES_PER_RECIPE = 5;
    // Largest page the search endpoint will return
    static final int MAX_PAGE_SIZE = 50;

    private final RecipeRepository recipeRepository;
    private final AppUserRepository appUserRepository;
    private final CategoryRepository categoryRepository;
    private final S3Service s3Service;

    public RecipeService(RecipeRepository recipeRepository, AppUserRepository appUserRepository,
                         CategoryRepository categoryRepository, S3Service s3Service) {
        this.recipeRepository = recipeRepository;
        this.appUserRepository = appUserRepository;
        this.categoryRepository = categoryRepository;
        this.s3Service = s3Service;
    }

    public RecipeResponse saveRecipe(RecipeRequest request, List<MultipartFile> images, AppUser appUser) {
        // The appUser from @AuthenticationPrincipal only has email (from the JWT).
        // Load the full user from the DB so JPA can properly set the foreign key.
        AppUser fullUser = appUserRepository.findByEmail(appUser.getEmail()).orElseThrow();

        Recipe recipe = new Recipe();
        recipe.setAppUser(fullUser);
        recipe.setTitle(request.title());
        recipe.setDescription(request.description());
        recipe.setInstructions(request.instructions());
        recipe.setPrepTime(request.prepTime());
        recipe.setCookTime(request.cookTime());
        recipe.setServingCount(request.servingCount());
        // look up the actual Category entities from the enum values sent by the frontend
        List<Category> categories = request.categories().stream()
                .map(cat -> categoryRepository.findById(cat).orElseThrow())
                .toList();
        recipe.setCategories(categories);
        recipe.setRating(0);
        recipe.setCreatedAt(new Date());
        recipe.setUpdatedAt(new Date());

        List<Ingredient> ingredients = request.ingredients().stream()
                .map(ing -> new Ingredient(ing.name(), ing.quantity(), ing.unitOfMeasurement(), recipe))
                .toList();
        recipe.setIngredients(ingredients);

        // Check every image BEFORE uploading any, so a rejected request leaves nothing behind in S3
        List<MultipartFile> files = images != null ? images : Collections.emptyList();
        if (files.size() > MAX_IMAGES_PER_RECIPE) {
            throw new GeneralException("A recipe can have at most " + MAX_IMAGES_PER_RECIPE + " images");
        }
        files.forEach(s3Service::requireImage);

        // Upload each image to S3, then create RecipeImage entities with the returned keys
        List<RecipeImage> recipeImages = files
                .stream()
                .map(file -> {
                    String s3Key = s3Service.uploadFile(file);
                    return new RecipeImage(s3Key, recipe);
                })
                .toList();
        recipe.setImages(recipeImages);

        recipeRepository.save(recipe);
        return convertToDto(recipe);
    }

    public List<RecipeResponse> getAllRecipes() {
        return recipeRepository.findAll().stream()
                .map(this::convertToDto)
                .toList();
    }

    public RecipeResponse getById(Long id) {
        return convertToDto(recipeRepository.findById(id).orElseThrow());
    }

    public boolean recipeOwnedByAppUser(String email, Long recipeId) {
        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow();
        return email.equals(recipe.getAppUser().getEmail());
    }

    // Updates a recipe's average rating score
    @Transactional
    public void updateRating(Long recipeId, double newScore) {
        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow();
        recipe.setRating(newScore);
    }

    // Toggles favourite: if already favourited, removes it. If not, adds it.
    // @Transactional means JPA tracks all changes to entities within this method
    // and auto-saves them when the method finishes — no manual save() needed.
    // If anything throws, all changes roll back automatically.
    @Transactional
    public RecipeResponse toggleFavourite(Long recipeId, String email) {
        AppUser user = appUserRepository.findByEmail(email).orElseThrow();
        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow();

        //TODO: user can't favourite their own recipe
        if (this.recipeOwnedByAppUser(email, recipeId)) {
            throw new GeneralException("Can't favourite your recipe");
        }

        // Must update BOTH sides in memory so the DTO reflects the current state.
        // JPA only syncs the owning side (user.favourites) to the DB —
        // it doesn't auto-update recipe.favouritedBy in memory.
        if (user.getFavourites().contains(recipe)) {
            user.getFavourites().remove(recipe);
            recipe.getFavouritedBy().remove(user); // already updated in db, but i updated in memory object too so i can get accurate dto
        } else {
            user.getFavourites().add(recipe);
            recipe.getFavouritedBy().add(user);
        }

        return convertToDto(recipe);
    }

    public List<RecipeResponse> getFavouriteRecipes(String email) {
        AppUser user = appUserRepository.findByEmail(email).orElseThrow();
        return user.getFavourites().stream().map(this::convertToDto).toList();
    }

    public boolean isSelectedInFavs(Long recipeId, String email){
return recipeRepository.isSelectedInFavs(recipeId, email);
    }

    public Page<RecipeResponse> searchAndFilter(SearchFilterRequest request) {
        String sortField = request.sortBy().getField();
        Sort sort = request.ascending()
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();

        return recipeRepository.searchAndFilter(
                request.query(), request.categories(),
                request.minPrep(), request.maxPrep(),
                request.minCook(), request.maxCook(),
                request.minRating(), request.maxRating(),
                request.minServings(), request.maxServings(),
                // page/size come from the client: clamp them so nobody can ask for 1,000,000 rows
                PageRequest.of(Math.max(0, request.page()), Math.clamp(request.size(), 1, MAX_PAGE_SIZE), sort)
        ).map(this::convertToDto);
    }

    public List<RecipeResponse> getAllByEmail(String email) {
        return recipeRepository.findByAppUserEmail(email).stream()
                .map(this::convertToDto)
                .toList();
    }

    public RecipeResponse convertToDto(Recipe recipe) {
        List<IngredientRequest> ingredients = recipe.getIngredients().stream()
                .map(ing -> new IngredientRequest(ing.getName(), ing.getQuantity(), ing.getUnitOfMeasurement().orElse(null)))
                .toList();

        // convert Category entities back to enum values for the API response
        List<RecipeCategory> categoryNames = recipe.getCategories().stream()
                .map(Category::getName)
                .toList();

        // generate a temporary presigned URL for each image so the frontend can display them
        List<String> imageUrls = recipe.getImages().stream()
                .map(img -> s3Service.generatePresignedUrl(img.getS3Key()))
                .toList();

        return new RecipeResponse(
                recipe.getId(),
                recipe.getAppUser().getDisplayName(),
                recipe.getTitle(),
                recipe.getDescription(),
                ingredients,
                imageUrls,
                recipe.getInstructions(),
                recipe.getPrepTime(),
                recipe.getCookTime(),
                recipe.getServingCount(),
                categoryNames,
                recipe.getFavouritedBy().size(),
                recipe.getRating()
        );
    }

    //    public void idk (){
//
//                                        Profile UmerQureshi = new SoftwareEngineer(
//                                                "Umer Qureshi",
//                                                "McMaster University",
//                                                "Computer Science",
//                                                "Toronto",
//                                                new String[]{
//                                                        "Backend Development",
//                                                        "Frontend Development",
//                                                        "Platform Architecture"}
//                                        );
//
//
//        System.out.println(Arrays.toString(UmerQureshi.getDomains()));
//
//    }
}
