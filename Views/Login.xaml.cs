namespace medviser.Views;

public sealed record LoginSubmittedEventArgs(string Email, string Password, bool RememberMe);

public partial class LoginView : ContentView
{
    public event EventHandler<LoginSubmittedEventArgs>? LoginSubmitted;
    public event EventHandler? GoogleSignInRequested;
    public event EventHandler? GitHubSignInRequested;

    public LoginView()
    {
        InitializeComponent();
    }

    public void SetBusy(bool isBusy)
    {
        EmailEntry.IsEnabled = !isBusy;
        PasswordEntry.IsEnabled = !isBusy;
        TogglePasswordButton.IsEnabled = !isBusy;
        RememberMeCheckBox.IsEnabled = !isBusy;
        SubmitButton.IsEnabled = !isBusy;
        GoogleButton.IsEnabled = !isBusy;
        GitHubButton.IsEnabled = !isBusy;

        SubmitButton.Text = isBusy ? "Մուտք է կատարվում…" : "Մուտք";
    }

    public void ClearPassword()
    {
        PasswordEntry.Text = string.Empty;
    }

    private void OnTogglePassword(object? sender, EventArgs e)
    {
        PasswordEntry.IsPassword = !PasswordEntry.IsPassword;
        TogglePasswordButton.Text = PasswordEntry.IsPassword ? "Ցույց տալ" : "Թաքցնել";
    }

    private void OnRememberMeTapped(object? sender, TappedEventArgs e)
    {
        if (RememberMeCheckBox.IsEnabled)
            RememberMeCheckBox.IsChecked = !RememberMeCheckBox.IsChecked;
    }

    private void OnSubmitClicked(object? sender, EventArgs e)
    {
        var email = EmailEntry.Text?.Trim() ?? string.Empty;
        var password = PasswordEntry.Text ?? string.Empty;
        LoginSubmitted?.Invoke(this, new LoginSubmittedEventArgs(email, password, RememberMeCheckBox.IsChecked));
    }

    private void OnGoogleClicked(object? sender, EventArgs e) =>
        GoogleSignInRequested?.Invoke(this, EventArgs.Empty);

    private void OnGitHubClicked(object? sender, EventArgs e) =>
        GitHubSignInRequested?.Invoke(this, EventArgs.Empty);
}