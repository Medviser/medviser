using System.Text.Json;
using medviser.Controllers;
using medviser.Data;
using medviser.Views;

namespace medviser.Pages;

public partial class AuthPage : ContentPage
{
    private const string DefaultAuthBaseUrl = "https://medviser.vercel.app/api/auth";

    private readonly BetterAuthClient _authClient;
    private readonly AuthController _authController;

    public AuthPage()
    {
        InitializeComponent();

        _authClient = new BetterAuthClient(DefaultAuthBaseUrl);
        _authController = new AuthController(_authClient);

        SetActiveTab(isLoginTab: true);
    }

    private void SetActiveTab(bool isLoginTab)
    {
        if (_authController.IsSubmitting)
            return;

        _authController.ClearMessages();
        SyncMessages();

        LoginViewControl.IsVisible = isLoginTab;
        RegisterViewControl.IsVisible = !isLoginTab;

        LoginTabButton.Opacity = isLoginTab ? 1.0 : 0.65;
        RegisterTabButton.Opacity = !isLoginTab ? 1.0 : 0.65;

        if (!isLoginTab)
        {
            if (!string.IsNullOrWhiteSpace(_authController.PendingVerificationEmail))
                RegisterViewControl.ShowOtp(_authController.PendingVerificationEmail);
            else
                RegisterViewControl.ShowRegistrationForm();
        }
    }

    private void SyncBusyState()
    {
        var busy = _authController.IsSubmitting;
        LoginTabButton.IsEnabled = !busy;
        RegisterTabButton.IsEnabled = !busy;
        LoginViewControl.SetBusy(busy);
        RegisterViewControl.SetBusy(busy);
    }

    private void SyncMessages()
    {
        var error = _authController.ErrorMessage;
        var info = _authController.InfoMessage;

        ErrorLabel.Text = error ?? string.Empty;
        ErrorLabel.IsVisible = !string.IsNullOrWhiteSpace(error);

        InfoLabel.Text = info ?? string.Empty;
        InfoLabel.IsVisible = !string.IsNullOrWhiteSpace(info);
    }

    private void ShowLocalError(string message)
    {
        InfoLabel.IsVisible = false;
        InfoLabel.Text = string.Empty;

        ErrorLabel.Text = message;
        ErrorLabel.IsVisible = true;
    }

    private void OnSelectLoginTab(object? sender, EventArgs e) => SetActiveTab(isLoginTab: true);

    private void OnSelectRegisterTab(object? sender, EventArgs e) => SetActiveTab(isLoginTab: false);

    private async void OnLoginSubmitted(object? sender, LoginSubmittedEventArgs e)
    {
        SyncBusyState();
        try
        {
            await _authController.LoginAsync(e.Email, e.Password, e.RememberMe);
            SyncMessages();

            if (_authController.LoginSucceeded)
            {
                LoginViewControl.ClearPassword();
                _authController.ConsumeLoginSuccess();

                if (string.IsNullOrWhiteSpace(_authController.InfoMessage))
                {
                    InfoLabel.Text = "Մուտքը հաջողվեց։";
                    InfoLabel.IsVisible = true;
                }
            }
        }
        finally
        {
            SyncBusyState();
        }
    }

    private async void OnRegisterSubmitted(object? sender, RegisterSubmittedEventArgs e)
    {
        SyncBusyState();
        try
        {
            await _authController.RegisterAsync(
                firstName: e.FirstName,
                lastName: e.LastName,
                email: e.Email,
                password: e.Password,
                specialty: e.Specialty,
                professionalStatus: e.ProfessionalStatus,
                workplace: e.Workplace,
                registryNumber: e.RegistryNumber,
                acceptedTerms: e.AcceptedTerms);

            SyncMessages();

            if (!string.IsNullOrWhiteSpace(_authController.PendingVerificationEmail))
            {
                RegisterViewControl.ShowOtp(_authController.PendingVerificationEmail);
            }
        }
        finally
        {
            SyncBusyState();
        }
    }

    private void OnOpenOtpRequested(object? sender, string email)
    {
        _authController.OpenVerification(email);
        SyncMessages();

        if (!string.IsNullOrWhiteSpace(_authController.PendingVerificationEmail))
        {
            RegisterViewControl.ShowOtp(_authController.PendingVerificationEmail);
        }
    }

    private async void OnVerifyOtpSubmitted(object? sender, string code)
    {
        SyncBusyState();
        try
        {
            var verified = false;
            await _authController.VerifyOtpAsync(code, () => verified = true);
            SyncMessages();

            if (verified)
            {
                RegisterViewControl.ShowRegistrationForm();
                SetActiveTab(isLoginTab: true);

                InfoLabel.Text = "Հաշիվը հաջողությամբ հաստատվեց։ Կարող եք մուտք գործել։";
                InfoLabel.IsVisible = true;
            }
        }
        finally
        {
            SyncBusyState();
        }
    }

    private async void OnResendOtpRequested(object? sender, EventArgs e)
    {
        SyncBusyState();
        try
        {
            await _authController.ResendOtpAsync();
            SyncMessages();
        }
        finally
        {
            SyncBusyState();
        }
    }

    private async void OnGoogleSignInRequested(object? sender, EventArgs e)
    {
        _authController.ClearMessages();
        SyncMessages();
        await DisplayAlertAsync("Տեղեկություն", "Google-ով մուտքը կմիացվի հաջորդ քայլով։", "Լավ");
    }

    private async void OnGitHubSignInRequested(object? sender, EventArgs e)
    {
        _authController.ClearMessages();
        SyncMessages();
        await DisplayAlertAsync("Տեղեկություն", "GitHub-ով մուտքը կմիացվի հաջորդ քայլով։", "Լավ");
    }
}