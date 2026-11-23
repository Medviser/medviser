namespace medviser.Components;

public partial class AchievementItem : ContentView
{
    public static readonly BindableProperty TitleProperty =
        BindableProperty.Create(nameof(Title), typeof(string), typeof(AchievementItem), string.Empty);

    public static readonly BindableProperty DescriptionProperty =
        BindableProperty.Create(nameof(Description), typeof(string), typeof(AchievementItem), string.Empty);

    public static readonly BindableProperty ImageSourceProperty =
        BindableProperty.Create(nameof(ImageSource), typeof(string), typeof(AchievementItem), string.Empty);

    public static readonly BindableProperty IsUnlockedProperty =
        BindableProperty.Create(
            nameof(IsUnlocked),
            typeof(bool),
            typeof(AchievementItem),
            false,
            propertyChanged: OnIsUnlockedChanged);

    public string Title
    {
        get => (string)GetValue(TitleProperty);
        set => SetValue(TitleProperty, value);
    }

    public string Description
    {
        get => (string)GetValue(DescriptionProperty);
        set => SetValue(DescriptionProperty, value);
    }

    public string ImageSource
    {
        get => (string)GetValue(ImageSourceProperty);
        set => SetValue(ImageSourceProperty, value);
    }

    public bool IsUnlocked
    {
        get => (bool)GetValue(IsUnlockedProperty);
        set => SetValue(IsUnlockedProperty, value);
    }

    public AchievementItem()
    {
        InitializeComponent();
        ApplyUnlockedState(IsUnlocked);
    }

    private static void OnIsUnlockedChanged(BindableObject bindable, object oldValue, object newValue)
    {
        if (bindable is AchievementItem control && newValue is bool unlocked)
        {
            control.ApplyUnlockedState(unlocked);
        }
    }

    private void ApplyUnlockedState(bool unlocked)
    {
        CardBorder.Opacity = unlocked ? 1.0 : 0.55;
        IconImage.Opacity = unlocked ? 1.0 : 0.65;
        StatusBadge.Text = unlocked ? "Բացված" : "Փակ";
    }
}