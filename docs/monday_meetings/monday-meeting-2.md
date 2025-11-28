
## Monday meeting 2 (task division)

We outlined the structure of our food pall application, outlining our base classes and the functionality that we will implement along with dividing the tasks.

* 2 People will work on the base classes (Mohamed and Mees)
* 2 People will work on javaFX (Anastasiia and Maria)
    -Anastasiia: Welcome scene
    -Maria: Single recipe scene
* 2 People will work on spring boot (İlke and Nicholas)
* Someone will copy paste the IP checkstyle for extra lines.

**Ask the TA next friday about:**
* Javadoc
* Line coverage

**We should start with the base classes:**
* Recipes
* Shopping list
* Ingredients (with the nutritional value inside the ingredient class)
* Preperation


Local functionality is handled using the config file.

**Personal recipeMocks**

* Favourites
* recipe_id (cross reference with the id on the server side, implemented using hashcode)

**Server side recipeMocks**

* add
* delete
* edit
* recipe_id (if there is a match, the user can add/delete/edit the recipeMocks)


**Classes and their fields:** 

**Ingredient(all of the nutrients are per 100 grams):** 
* Protein
* Fat
* Carbs
* Calories

**Recipe:**
* List of the class recipeMock ingredient.
* Preperation (as a class)
* Favourite
* Listing all of the ingredients.
* Nutritional value 
* Quantity list of all the individual ingredients.
* Name
* Scaling recipeMocks (servings)

**Recipe ingredient:**

* Ingredient
* Amount
* Unit (enum for all of the different units like teaspoon, tablespoon gallon etc)

**Preperation:**

* Listing the steps

 


















