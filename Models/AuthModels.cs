using System.Net;

namespace medviser.Models;

public sealed record CurrentUser(
    string Id,
    string? Email = null,
    string? Name = null);

public sealed record RegisterRequest(
    string FirstName,
    string LastName,
    string Email,
    string Password,
    string Specialty,
    string ProfessionalStatus,
    string Workplace,
    string? RegistryNumber,
    bool AcceptedTerms);

public sealed class AuthHttpException : IOException
{
    public HttpStatusCode StatusCode { get; }
    public int Status => (int)StatusCode;
    public string? Code { get; }

    public AuthHttpException(HttpStatusCode statusCode, string? code)
        : base($"Auth HTTP {(int)statusCode}{(string.IsNullOrWhiteSpace(code) ? string.Empty : $" ({code})")}")
    {
        StatusCode = statusCode;
        Code = code;
    }
}