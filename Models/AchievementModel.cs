using System;
using System.Collections.Generic;
using System.Text;

namespace medviser.Models;

public class AchievementModel
{
    public string Title { get; init; } = string.Empty;
    public string Description { get; init; } = string.Empty;
    public string ImageSource { get; init; } = string.Empty;
    public bool IsUnlocked { get; set; }
}