package com.lievito.app.core.presentation.navigation

object Screen {
    object Auth {
        const val WELCOME = "welcome"
        const val ABOUTYOU = "about_you"
        const val PREFERENCES = "preferences"
        const val LOGIN = "login"
        const val REGISTERCREDENTIALS = "register_credentials"
        const val REGISTERUSERNAME = "register_username"
        const val FORGOTPASSWORD = "forgot_password"
        const val RESETPASSWORD = "reset_password"
        const val COMPLETEPROFILE = "complete_profile"
    }

    object Home {
        const val MAIN = "home"
    }

    object Recipe {
        const val LIST = "recipe_list"
        const val CREATE = "create_recipe"
        const val DETAIL = "recipe_detail/{recipeId}"
        const val EDIT = "edit_recipe/{recipeId}"

        fun detailRoute(recipeId: String) = "recipe_detail/$recipeId"
        fun editRoute(recipeId: String) = "edit_recipe/$recipeId"
    }


    object Post {
        const val FEED = "post_feed"
        const val FEED_WITH_POST = "post_feed?postId={postId}"
        const val NEW_EDIT = "edit_post?postId={postId}"

        fun feedRoute(postId: String? = null) = if (postId != null) "post_feed?postId=$postId" else "post_feed"
        fun editRoute(postId: String) = "edit_post?postId=$postId"
        fun newRoute() = "edit_post"
    }

    object Starter{
        const val OVERVIEW = "starters_list"
        const val CREATE = "create_starter"
        const val CREATE_FROM_RECIPE = "create_starter?recipeId={recipeId}"
        const val DETAILS = "starter_details/{starterId}"
        const val EDIT = "edit_starter/{starterId}"
        const val RECIPE_LIST = "starter_recipe_list"
        const val FEEDING_HISTORY = "feeding_history/{starterId}"

        fun detailRoute(starterId: String) = "starter_details/$starterId"
        fun createFromRecipeRoute(recipeId: String) = "create_starter?recipeId=$recipeId"
    }

    object Debug {
        const val MENU = "debug_menu"
        const val IMAGEPICKERTEST = "image_picker_test"
        const val PREFERENCES = "debug_preference"
        const val BAKING = "debug_baking"
        const val FOLLOWERS = "debug_followers"
    }

    object Baking {
        const val LIST = "baking_list"
        const val SESSION = "baking_session/{bakingId}"
        const val OVERVIEW = "baking_overview/{bakingId}"

        fun listRoute() = "baking_list"
        fun sessionRoute(bakingId: String) = "baking_session/$bakingId"
        fun sessionNewRoute(recipeId: String) = "baking_session/new:$recipeId"
        fun overviewRoute(bakingId: String) = "baking_overview/$bakingId"
    }

    object Profile {
        const val DETAIL = "profile/{userId}"
        const val ME = "profile/me"
        const val SEARCH = "profile_search"
        const val EDIT = "profile_edit"
        const val SETTINGS = "profile_settings"
        const val PRIVACY_SETTINGS = "profile_privacy_settings"

        fun detailRoute(userId: String) = "profile/$userId"
    }
}
