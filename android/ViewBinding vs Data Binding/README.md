# Android – ViewBinding vs DataBinding

<img src="images/Android ViewBinding vs DataBinding Guide.png"
alt="Android ViewBinding vs DataBinding Guide"
width="900"/>

## 1. What is ViewBinding?

ViewBinding is a feature that generates binding classes for XML layouts.

It provides type-safe access to views without using `findViewById()`.

### Enable ViewBinding

In `build.gradle.kts`:

```kotlin
android {
    buildFeatures {
        viewBinding = true
    }
}
```

### Example

**activity_main.xml**

```xml
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">

    <TextView
        android:id="@+id/tvName"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"/>

    <Button
        android:id="@+id/btnSubmit"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Submit"/>

</LinearLayout>
```

**MainActivity.kt**

```kotlin
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvName.text = "Hello Android"

        binding.btnSubmit.setOnClickListener {
            binding.tvName.text = "Welcome!"
        }
    }
}
```

### Benefits

- Type-safe view access.
- Null safety for views.
- No `findViewById()`.
- Simple and lightweight.
- Less boilerplate code.

## 2. What is DataBinding?

DataBinding is a Jetpack library that allows UI components to bind directly to application data using XML expressions.

It supports:
- Binding data to XML views.
- Observable data.
- Two-way data binding.
- Binding expressions.
- Event handling.

### Enable DataBinding

In `build.gradle.kts`:

```kotlin
android {
    buildFeatures {
        dataBinding = true
    }
}
```

### Example

**activity_main.xml**

```xml
<layout
    xmlns:android="http://schemas.android.com/apk/res/android">

    <data>
        <variable
            name="userName"
            type="String"/>
    </data>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@{userName}"/>

    </LinearLayout>

</layout>
```

**MainActivity.kt**

```kotlin
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DataBindingUtil.setContentView(
            this,
            R.layout.activity_main
        )

        binding.userName = "Kedar"
    }
}
```

### DataBinding with ViewModel

```kotlin
class UserViewModel : ViewModel() {

    val userName = MutableLiveData("Kedar")
}
```

In XML:

```xml
<data>
    <variable
        name="viewModel"
        type="com.example.UserViewModel"/>
</data>

<TextView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@{viewModel.userName}"/>
```

In Activity:

```kotlin
binding.lifecycleOwner = this
binding.viewModel = viewModel
```

**Important:** Setting `lifecycleOwner` allows DataBinding to observe lifecycle-aware data such as LiveData.

## 3. Two-Way DataBinding

Two-way binding allows changes in the UI to update the underlying data and vice versa.

Example:

```xml
<EditText
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="@={viewModel.userName}"/>
```

`@={}` represents two-way binding.

**Use case:** Forms, input fields, and data-driven UI.

## 4. ViewBinding vs DataBinding

| Feature | ViewBinding | DataBinding |
|---|---|---|
| Type safety | Yes | Yes |
| Null safety | Yes | Yes |
| findViewById() | Not required | Not required |
| XML expressions | No | Yes |
| Two-way binding | No | Yes |
| Observable data binding | Manual collection | Supported |
| Setup complexity | Simple | More configuration |
| Best for | Simple view access | Data-driven UI |

## 5. Advantages and Disadvantages

### ViewBinding

**Advantages:**
- Simple implementation.
- Lightweight.
- Type-safe access.
- Easier debugging.
- Less XML complexity.

**Disadvantages:**
- No direct XML data binding.
- No two-way binding.
- Data updates must be handled in Kotlin.

### DataBinding

**Advantages:**
- Direct UI and data binding.
- Supports observable data.
- Supports two-way binding.
- Reduces some UI boilerplate.
- Supports binding expressions.

**Disadvantages:**
- More setup.
- XML expressions can become complex.
- Debug