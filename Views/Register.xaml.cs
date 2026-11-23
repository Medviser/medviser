namespace medviser.Views;

public sealed record RegisterSubmittedEventArgs(
    string FirstName,
    string LastName,
    string Email,
    string Password,
    string Specialty,
    string ProfessionalStatus,
    string Workplace,
    string RegistryNumber,
    bool AcceptedTerms);

public partial class RegisterView : ContentView
{
    private readonly List<string> _specialties = ["Ընտանեկան բժշկություն"];
    private readonly List<string> _statuses = ["Բժիշկ", "Միջին բուժաշխատող", "Օրդինատոր", "Ուսանող"];
    private string? _pendingEmail;

    public event EventHandler<RegisterSubmittedEventArgs>? RegisterSubmitted;
    public event EventHandler<string>? OpenOtpRequested;
    public event EventHandler<string>? VerifyOtpSubmitted;
    public event EventHandler? ResendOtpRequested;

    public string EmailText => EmailEntry.Text?.Trim() ?? string.Empty;

    public RegisterView()
    {
        InitializeComponent();

        SpecialtyPicker.ItemsSource = _specialties;
        SpecialtyPicker.SelectedIndex = 0;

        StatusPicker.ItemsSource = _statuses;
        StatusPicker.SelectedIndex = 0;
    }

    public void SetBusy(bool isBusy)
    {
        FirstNameEntry.IsEnabled = !isBusy;
        LastNameEntry.IsEnabled = !isBusy;
        EmailEntry.IsEnabled = !isBusy;
        SpecialtyPicker.IsEnabled = !isBusy;
        StatusPicker.IsEnabled = !isBusy;
        WorkplaceEntry.IsEnabled = !isBusy;
        RegistryNumberEntry.IsEnabled = !isBusy;
        PasswordEntry.IsEnabled = !isBusy;
        TogglePasswordButton.IsEnabled = !isBusy;
        TermsCheckBox.IsEnabled = !isBusy;
        SubmitButton.IsEnabled = !isBusy;
        OpenOtpButton.IsEnabled = !isBusy;

        OtpCodeEntry.IsEnabled = !isBusy;
        VerifyOtpButton.IsEnabled = !isBusy;
        ResendOtpButton.IsEnabled = !isBusy;
        BackButton.IsEnabled = !isBusy;

        SubmitButton.Text = isBusy ? "Գրանցվում է…" : "Գրանցվել";
    }

    public void ShowOtp(string email)
    {
        _pendingEmail = email;
        FormPanel.IsVisible = false;
        OtpPanel.IsVisible = true;
        OtpPromptLabel.Text = $"Մուտքագրեք {email} հասցեին ուղարկված հաստատման կոդը";
        OtpCodeEntry.Text = string.Empty;
    }

    public void ShowRegistrationForm()
    {
        _pendingEmail = null;
        OtpPanel.IsVisible = false;
        FormPanel.IsVisible = true;
    }

    private void OnTogglePassword(object? sender, EventArgs e)
    {
        PasswordEntry.IsPassword = !PasswordEntry.IsPassword;
        TogglePasswordButton.Text = PasswordEntry.IsPassword ? "Ցույց տալ" : "Թաքցնել";
    }

    private void OnTermsTapped(object? sender, TappedEventArgs e)
    {
        if (TermsCheckBox.IsEnabled)
            TermsCheckBox.IsChecked = !TermsCheckBox.IsChecked;
    }

    private void OnSubmitClicked(object? sender, EventArgs e)
    {
        RegisterSubmitted?.Invoke(this, new RegisterSubmittedEventArgs(
            FirstNameEntry.Text?.Trim() ?? string.Empty,
            LastNameEntry.Text?.Trim() ?? string.Empty,
            EmailEntry.Text?.Trim() ?? string.Empty,
            PasswordEntry.Text ?? string.Empty,
            SpecialtyPicker.SelectedItem?.ToString() ?? string.Empty,
            StatusPicker.SelectedItem?.ToString() ?? string.Empty,
            WorkplaceEntry.Text?.Trim() ?? string.Empty,
            RegistryNumberEntry.Text?.Trim() ?? string.Empty,
            TermsCheckBox.IsChecked));
    }

    private void OnOpenOtpClicked(object? sender, EventArgs e) =>
        OpenOtpRequested?.Invoke(this, EmailText);

    private void OnVerifyOtpClicked(object? sender, EventArgs e)
    {
        var code = new string((OtpCodeEntry.Text ?? string.Empty).Where(char.IsDigit).ToArray());
        VerifyOtpSubmitted?.Invoke(this, code);
    }

    private void OnResendOtpClicked(object? sender, EventArgs e) =>
        ResendOtpRequested?.Invoke(this, EventArgs.Empty);

    private void OnBackClicked(object? sender, EventArgs e) =>
        ShowRegistrationForm();
}