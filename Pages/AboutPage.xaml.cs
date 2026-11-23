using Microsoft.Maui.ApplicationModel;
using Microsoft.Maui.ApplicationModel.Communication;
using Microsoft.Maui.ApplicationModel.DataTransfer;

namespace medviser.Pages;

public partial class AboutPage : ContentPage
{
    private const string SupportEmail = "support@medviser.am";

    public AboutPage()
    {
        InitializeComponent();
        VersionLabel.Text = $"Տարբերակ {AppInfo.Current.VersionString}";
    }

    private async void OnRateAppClicked(object? sender, EventArgs e)
    {
        try
        {
            var packageName = AppInfo.Current.PackageName;
            var playStoreUri = new Uri($"https://play.google.com/store/apps/details?id={packageName}");
            await Launcher.Default.OpenAsync(playStoreUri);
        }
        catch (Exception ex)
        {
            await DisplayAlertAsync("Սխալ", $"Չհաջողվեց բացել խանութը։ {ex.Message}", "Լավ");
        }
    }

    private async void OnContactUsClicked(object? sender, EventArgs e)
    {
        try
        {
            if (!Email.Default.IsComposeSupported)
            {
                await DisplayAlertAsync("Տեղեկություն", "Էլ․ փոստի հավելվածը հասանելի չէ այս սարքում։", "Լավ");
                return;
            }

            var message = new EmailMessage
            {
                Subject = $"Medviser v{AppInfo.Current.VersionString} — Հետադարձ կապ",
                To = new List<string> { SupportEmail }
            };

            await Email.Default.ComposeAsync(message);
        }
        catch (Exception ex)
        {
            await DisplayAlertAsync("Սխալ", $"Չհաջողվեց բացել նամակի պատուհանը։ {ex.Message}", "Լավ");
        }
    }

    private async void OnShareAppClicked(object? sender, EventArgs e)
    {
        try
        {
            await Share.Default.RequestAsync(new ShareTextRequest
            {
                Title = "Կիսվել Medviser-ով",
                Text = "Medviser — մոբայլ հավելված ՀՀ բուժաշխատողների մասնագիտական գործունեության հավաստագրման թեստերին նախապատրաստվելու համար։"
            });
        }
        catch (Exception ex)
        {
            await DisplayAlertAsync("Սխալ", $"Չհաջողվեց կիսվել հավելվածով։ {ex.Message}", "Լավ");
        }
    }
}