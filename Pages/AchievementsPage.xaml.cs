using medviser.Components;
using medviser.Models;

namespace medviser.Pages;

public partial class AchievementsPage : ContentPage
{
    public AchievementsPage()
    {
        InitializeComponent();

        var items = GetDefaultAchievements();
        foreach (var item in items)
        {
            var view = new AchievementItem
            {
                Title = item.Title,
                Description = item.Description,
                ImageSource = item.ImageSource,
                IsUnlocked = item.IsUnlocked
            };
            AchievementsContainer.Add(view);
        }
    }

    private static List<AchievementModel> GetDefaultAchievements() =>
    [
        new AchievementModel
        {
            Title = "Առաջին քայլ",
            Description = "Անցել է առաջին հարցը։",
            IsUnlocked = true,
            ImageSource = "first_step.png"
        },
        new AchievementModel
        {
            Title = "Անհապաղ օգնություն",
            Description = "Ճիշտ պատասխանել առաջին 5 հարցին անընդմեջ։",
            IsUnlocked = false,
            ImageSource = "immediate_help.png"
        },
        new AchievementModel
        {
            Title = "Անսխալ դիագնոզ",
            Description = "Ավարտել 10 հարցից բաղկացած թեստը առանց որևէ սխալի (100% արդյունք)։",
            IsUnlocked = false,
            ImageSource = "correct_diagnose.png"
        },
        new AchievementModel
        {
            Title = "Շտապօգնության արագություն",
            Description = "10 հարցին պատասխանել շատ արագ (օրինակ՝ վայրկյանների ընթացքում):",
            IsUnlocked = false,
            ImageSource = "emergency_speed.png"
        },
        new AchievementModel
        {
            Title = "Առողջ սովորություն",
            Description = "Մտնել հավելված և լուծել հարցեր 3 կամ 7 օր անընդմեջ։",
            IsUnlocked = false,
            ImageSource = "healthy_streak.png"
        },
        new AchievementModel
        {
            Title = "Բժշկական գիտությունների դոկտոր",
            Description = "Հավաքել ընդհանուր 100 կամ 500 ճիշտ պատասխան։",
            IsUnlocked = false,
            ImageSource = "science_graduation.png"
        },
        new AchievementModel
        {
            Title = "Բախտի բանալի",
            Description = "Օգտագործել գլխավոր մենյուի մեջտեղի զառի կոճակը 50 անգամ։",
            IsUnlocked = false,
            ImageSource = "key_of_luck.png"
        }
    ];
}