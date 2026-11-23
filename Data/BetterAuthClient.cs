using medviser.Models;
using System;
using System.Collections.Generic;
using System.Net;
using System.Net.Http.Headers;
using System.Text;
using System.Text.Json;
using System.Text.RegularExpressions;

namespace medviser.Data;

internal class BetterAuthClient
{
    private const string AuthOrigin = "https://medviser.vercel.app";
    private const string SignUpPath = "sign-up/email";
    private const string SignInPath = "sign-in/email";
    private const string VerifyOtpPath = "email-otp/verify-email";
    private const string ResendOtpPath = "email-otp/send-verification-otp";
    private const string SessionPath = "get-session";
    private const string SignOutPath = "sign-out";

    private static readonly Regex ErrorCodePattern = new("^[A-Z_][A-Z0-9_]{0,79}$", RegexOptions.Compiled);

    public string BaseUrl { get; }

    private readonly CookieContainer _cookieContainer;
    private readonly HttpClient _httpClient;

    public BetterAuthClient(string baseUrl)
    {
        if (string.IsNullOrWhiteSpace(baseUrl))
            throw new ArgumentException("Base URL is required.", nameof(baseUrl));

        BaseUrl = baseUrl.Trim().TrimEnd('/');

        _cookieContainer = new CookieContainer();
        var handler = new HttpClientHandler
        {
            CookieContainer = _cookieContainer,
            UseCookies = true,
            AllowAutoRedirect = false
        };

        _httpClient = new HttpClient(handler)
        {
            Timeout = TimeSpan.FromSeconds(15)
        };
        _httpClient.DefaultRequestHeaders.Accept.Add(new MediaTypeWithQualityHeaderValue("application/json"));
    }

    public async Task SignUpAsync(RegisterRequest requestData, CancellationToken cancellationToken = default)
    {
        var firstName = requestData.FirstName.Trim();
        var lastName = requestData.LastName.Trim();
        var fullName = $"{firstName} {lastName}".Trim();

        var payload = new Dictionary<string, object?>
        {
            ["name"] = fullName,
            ["firstName"] = firstName,
            ["lastName"] = lastName,
            ["email"] = requestData.Email.Trim(),
            ["password"] = requestData.Password,
            ["specialty"] = requestData.Specialty.Trim(),
            ["professionalStatus"] = requestData.ProfessionalStatus.Trim(),
            ["workplace"] = requestData.Workplace.Trim(),
            ["acceptedTerms"] = requestData.AcceptedTerms
        };

        if (!string.IsNullOrWhiteSpace(requestData.RegistryNumber))
        {
            payload["registryNumber"] = requestData.RegistryNumber.Trim();
        }

        await SendRequestAsync(SignUpPath, payload, cancellationToken);
    }

    public async Task<CurrentUser?> SignInAsync(string email, string password, CancellationToken cancellationToken = default)
    {
        var payload = new Dictionary<string, object?>
        {
            ["email"] = email.Trim(),
            ["password"] = password
        };

        await SendRequestAsync(SignInPath, payload, cancellationToken);
        var sessionRaw = await SendRequestAsync(SessionPath, payload: null, cancellationToken);
        return ParseSessionUser(sessionRaw);
    }

    public async Task VerifyOtpAsync(string email, string code, CancellationToken cancellationToken = default)
    {
        var payload = new Dictionary<string, object?>
        {
            ["email"] = email.Trim(),
            ["otp"] = code.Trim()
        };

        await SendRequestAsync(VerifyOtpPath, payload, cancellationToken);
    }

    public async Task ResendOtpAsync(string email, CancellationToken cancellationToken = default)
    {
        var payload = new Dictionary<string, object?>
        {
            ["email"] = email.Trim(),
            ["type"] = "email-verification"
        };

        await SendRequestAsync(ResendOtpPath, payload, cancellationToken);
    }

    public async Task<CurrentUser?> GetSessionUserAsync(CancellationToken cancellationToken = default)
    {
        var sessionRaw = await SendRequestAsync(SessionPath, payload: null, cancellationToken);
        return ParseSessionUser(sessionRaw);
    }

    public async Task SignOutAsync(CancellationToken cancellationToken = default)
    {
        await SendRequestAsync(SignOutPath, new Dictionary<string, object?>(), cancellationToken);
        ClearCookies();
    }

    private void ClearCookies()
    {
        if (Uri.TryCreate(BaseUrl, UriKind.Absolute, out var uri))
        {
            foreach (Cookie cookie in _cookieContainer.GetCookies(uri))
            {
                cookie.Expired = true;
            }
        }
    }

    private static CurrentUser? ParseSessionUser(string sessionRaw)
    {
        if (string.IsNullOrWhiteSpace(sessionRaw))
            return null;

        using var doc = JsonDocument.Parse(sessionRaw);
        if (doc.RootElement.ValueKind != JsonValueKind.Object)
            return null;

        if (!doc.RootElement.TryGetProperty("session", out var sessionEl) ||
            sessionEl.ValueKind != JsonValueKind.Object ||
            sessionEl.EnumerateObject().MoveNext() == false)
        {
            return null;
        }

        if (!doc.RootElement.TryGetProperty("user", out var userEl) ||
            userEl.ValueKind != JsonValueKind.Object)
        {
            return null;
        }

        var userId = userEl.TryGetProperty("id", out var idEl) && idEl.ValueKind == JsonValueKind.String
            ? idEl.GetString()
            : null;

        if (string.IsNullOrWhiteSpace(userId))
            return null;

        var email = userEl.TryGetProperty("email", out var emailEl) && emailEl.ValueKind == JsonValueKind.String && !string.IsNullOrWhiteSpace(emailEl.GetString())
            ? emailEl.GetString()
            : null;

        var name = userEl.TryGetProperty("name", out var nameEl) && nameEl.ValueKind == JsonValueKind.String && !string.IsNullOrWhiteSpace(nameEl.GetString())
            ? nameEl.GetString()
            : null;

        return new CurrentUser(userId!, email, name);
    }

    private async Task<string> SendRequestAsync(
        string path,
        Dictionary<string, object?>? payload,
        CancellationToken cancellationToken)
    {
        var cleanPath = path.TrimStart('/');
        var uri = new Uri($"{BaseUrl}/{cleanPath}");

        if (!string.Equals(uri.Scheme, Uri.UriSchemeHttps, StringComparison.OrdinalIgnoreCase))
        {
            throw new IOException("BetterAuth requires HTTPS");
        }

        using var request = new HttpRequestMessage(payload is null ? HttpMethod.Get : HttpMethod.Post, uri);

        if (payload is not null)
        {
            request.Headers.TryAddWithoutValidation("Origin", AuthOrigin);
            var json = JsonSerializer.Serialize(payload);
            request.Content = new StringContent(json, Encoding.UTF8, "application/json");
        }

        using var response = await _httpClient.SendAsync(request, cancellationToken);
        var bodyText = await response.Content.ReadAsStringAsync(cancellationToken);

        if (!response.IsSuccessStatusCode)
        {
            var errorCode = ExtractErrorCode(bodyText);
            throw new AuthHttpException(response.StatusCode, errorCode);
        }

        return bodyText;
    }

    private static string? ExtractErrorCode(string? errorBody)
    {
        if (string.IsNullOrWhiteSpace(errorBody))
            return null;

        try
        {
            using var doc = JsonDocument.Parse(errorBody);
            if (doc.RootElement.ValueKind == JsonValueKind.Object &&
                doc.RootElement.TryGetProperty("code", out var codeEl) &&
                codeEl.ValueKind == JsonValueKind.String)
            {
                var code = codeEl.GetString();
                if (!string.IsNullOrWhiteSpace(code) && ErrorCodePattern.IsMatch(code))
                {
                    return code;
                }
            }
        }
        catch (JsonException)
        {
            // Ignore non-JSON error bodies
        }

        return null;
    }
}