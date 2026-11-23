using System.Text.Json;
using medviser.Data;
using medviser.Models;

namespace medviser.Controllers;

public sealed class AuthController
{
    private readonly BetterAuthClient _authClient;

    internal AuthController(BetterAuthClient authClient)
    {
        _authClient = authClient;
    }

    public bool IsSubmitting { get; private set; }
    public string? ErrorMessage { get; private set; }
    public string? InfoMessage { get; private set; }
    public string? PendingVerificationEmail { get; private set; }
    public CurrentUser? CurrentUser { get; private set; }
    public bool IsAuthenticated { get; private set; }
    public bool LoginSucceeded { get; private set; }

    public async Task LoginAsync(string email, string password, bool rememberMe = false)
    {
        if (IsSubmitting) return;

        var cleanEmail = email.Trim();
        if (string.IsNullOrEmpty(cleanEmail) || string.IsNullOrEmpty(password))
        {
            ErrorMessage = "Լրացրեք հեռախոսահամարը/էլ․ փոստը և գաղտնաբառը։";
            return;
        }

        await ExecuteAuthAsync("Չհաջողվեց մուտք գործել։", async () =>
        {
            var user = await _authClient.SignInAsync(cleanEmail, password);
            if (user is null)
            {
                CurrentUser = null;
                IsAuthenticated = false;
                LoginSucceeded = false;
                ErrorMessage = "Չհաջողվեց հաստատել մուտքի սեսիան։";
            }
            else
            {
                CurrentUser = user with { Email = user.Email ?? cleanEmail };
                IsAuthenticated = true;
                LoginSucceeded = true;
                if (rememberMe)
                {
                    InfoMessage = "Սեսիան պահպանված է։";
                }
            }
        });
    }

    public async Task RegisterAsync(
        string firstName,
        string lastName,
        string email,
        string password,
        string specialty,
        string professionalStatus,
        string workplace,
        string registryNumber,
        bool acceptedTerms)
    {
        if (IsSubmitting) return;

        var cleanFirst = firstName.Trim();
        var cleanLast = lastName.Trim();
        var cleanEmail = email.Trim();
        var cleanSpecialty = specialty.Trim();
        var cleanStatus = professionalStatus.Trim();
        var cleanWorkplace = workplace.Trim();

        if (string.IsNullOrEmpty(cleanFirst) ||
            string.IsNullOrEmpty(cleanLast) ||
            string.IsNullOrEmpty(cleanEmail) ||
            password.Length < 8 ||
            string.IsNullOrEmpty(cleanSpecialty) ||
            string.IsNullOrEmpty(cleanStatus) ||
            string.IsNullOrEmpty(cleanWorkplace) ||
            !acceptedTerms)
        {
            ErrorMessage = "Լրացրեք բոլոր պարտադիր դաշտերը (գաղտնաբառը՝ առնվազն 8 նիշ) և հաստատեք պայմանները։";
            return;
        }

        var payload = new RegisterRequest(
            FirstName: cleanFirst,
            LastName: cleanLast,
            Email: cleanEmail,
            Password: password,
            Specialty: cleanSpecialty,
            ProfessionalStatus: cleanStatus,
            Workplace: cleanWorkplace,
            RegistryNumber: string.IsNullOrWhiteSpace(registryNumber) ? null : registryNumber.Trim(),
            AcceptedTerms: acceptedTerms);

        await ExecuteAuthAsync("Չհաջողվեց գրանցվել։", async () =>
        {
            await _authClient.SignUpAsync(payload);
            PendingVerificationEmail = cleanEmail;
            InfoMessage = $"Հաստատման կոդն ուղարկվել է {cleanEmail} հասցեին։";
        });
    }

    public void OpenVerification(string email)
    {
        if (IsSubmitting) return;

        var cleanEmail = email.Trim();
        if (string.IsNullOrEmpty(cleanEmail))
        {
            ErrorMessage = "Նախ մուտքագրեք էլ․ փոստը կամ հեռախոսահամարը։";
            return;
        }

        ClearMessages();
        PendingVerificationEmail = cleanEmail;
    }

    public async Task VerifyOtpAsync(string code, Action? onVerified = null)
    {
        if (IsSubmitting) return;
        if (string.IsNullOrWhiteSpace(PendingVerificationEmail)) return;

        var cleanCode = code.Trim();
        if (string.IsNullOrEmpty(cleanCode))
        {
            ErrorMessage = "Մուտքագրեք հաստատման կոդը։";
            return;
        }

        var target = PendingVerificationEmail!;
        await ExecuteAuthAsync("Չհաջողվեց հաստատել կոդը։", async () =>
        {
            await _authClient.VerifyOtpAsync(target, cleanCode);
            PendingVerificationEmail = null;
            InfoMessage = "Հաշիվը հաջողությամբ հաստատվեց։";
            onVerified?.Invoke();
        });
    }

    public async Task ResendOtpAsync()
    {
        if (IsSubmitting) return;
        if (string.IsNullOrWhiteSpace(PendingVerificationEmail)) return;

        var target = PendingVerificationEmail!;
        await ExecuteAuthAsync("Չհաջողվեց կրկին ուղարկել կոդը։", async () =>
        {
            await _authClient.ResendOtpAsync(target);
            InfoMessage = "Կոդը նորից ուղարկվեց։ Ստուգեք նաև Spam բաժինը։";
        });
    }

    public async Task RefreshSessionAsync()
    {
        if (IsSubmitting) return;

        try
        {
            var user = await _authClient.GetSessionUserAsync();
            CurrentUser = user;
            IsAuthenticated = user is not null;
        }
        catch
        {
            CurrentUser = null;
            IsAuthenticated = false;
        }
    }

    public async Task LogoutAsync()
    {
        if (IsSubmitting) return;

        await ExecuteAuthAsync("Չհաջողվեց դուրս գալ համակարգից։", async () =>
        {
            await _authClient.SignOutAsync();
            CurrentUser = null;
            IsAuthenticated = false;
            LoginSucceeded = false;
            PendingVerificationEmail = null;
        });
    }

    public void ConsumeLoginSuccess() => LoginSucceeded = false;

    public void ClearMessages()
    {
        ErrorMessage = null;
        InfoMessage = null;
    }

    private async Task ExecuteAuthAsync(string defaultError, Func<Task> block)
    {
        if (IsSubmitting) return;

        ClearMessages();
        IsSubmitting = true;

        try
        {
            await block();
        }
        catch (AuthHttpException ex)
        {
            var codePart = string.IsNullOrWhiteSpace(ex.Code) ? string.Empty : $" · {ex.Code}";
            ErrorMessage = ex.Code == "EMAIL_NOT_VERIFIED"
                ? "Նախ հաստատեք ձեր էլ․ փոստը։"
                : ex.Status == 429
                    ? "Չափազանց շատ հարցումներ։ Փորձեք ավելի ուշ։"
                    : $"{defaultError} (HTTP {ex.Status}{codePart})";
        }
        catch (HttpRequestException)
        {
            ErrorMessage = "Չհաջողվեց կապվել BetterAuth սերվերին։ Ստուգեք ինտերնետ կապը։";
        }
        catch (IOException)
        {
            ErrorMessage = "Չհաջողվեց կապվել BetterAuth սերվերին։ Ստուգեք ինտերնետ կապը։";
        }
        catch (JsonException)
        {
            ErrorMessage = "Սերվերի պատասխանի ֆորմատը սխալ է։";
        }
        catch (Exception ex)
        {
            ErrorMessage = string.IsNullOrWhiteSpace(ex.Message) ? defaultError : ex.Message;
        }
        finally
        {
            IsSubmitting = false;
        }
    }
}