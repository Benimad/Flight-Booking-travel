# Kids-Learning Application Rules

## Design Guidelines

### Child-Friendly Interface Requirements
- Use bright, joyful colors from the defined palette
- Implement large, rounded buttons (minimum 64dp height)
- Apply generous padding and spacing (minimum 16dp)
- Use simple, clear navigation patterns
- Ensure high contrast for better readability
- Implement immediate visual feedback for all interactions

### Color Usage Rules
- Primary Blue (#4A90E2) for navigation and main elements
- Primary Green (#7ED321) for success states and validation
- Primary Orange (#F5A623) for Arabic alphabet features
- Primary Purple (#9013FE) for French alphabet features
- Rainbow colors for letter tiles using getRainbowColor() function
- White backgrounds with subtle gradients for cards

### Typography Standards
- Use sans-serif fonts exclusively
- Minimum text size: 14sp for body text
- Letter display: minimum 32sp, up to 200sp for canvas
- Bold weights for titles and important elements
- Center alignment for letter displays
- Left alignment for body text

## Technical Architecture Rules

### MVVM Pattern Enforcement
- All screens must use ViewModels for state management
- Repository pattern for data access
- Compose UI with state hoisting
- No direct database access from UI components

### Navigation Standards
- Use Navigation Compose for all screen transitions
- Implement proper back stack management
- Pass data through navigation arguments
- Handle deep linking appropriately

### Performance Guidelines
- Lazy loading for letter grids
- Efficient Canvas drawing with path management
- Proper lifecycle management for audio resources
- Memory-conscious image loading

## Educational Content Rules

### Alphabet Implementation
- Arabic: Exactly 28 letters with authentic pronunciation
- French: Exactly 26 letters with proper phonetics
- Each letter must have associated audio file
- Consistent naming convention for letter IDs

### Learning Progression
- Track completion status for each letter
- Implement progressive difficulty
- Provide positive reinforcement for all attempts
- Save progress automatically and frequently

### Audio Integration
- All letter sounds must be child-appropriate
- UI sounds should be subtle and non-intrusive
- Implement proper audio cleanup on screen exit
- Support audio on/off toggle in settings

## Code Quality Standards

### Kotlin Best Practices
- Use data classes for models
- Implement proper null safety
- Use coroutines for async operations
- Follow naming conventions (camelCase, PascalCase)

### Compose Guidelines
- Use remember for state management
- Implement proper recomposition optimization
- Create reusable composable components
- Use Material 3 design system

### Testing Requirements
- Unit tests for ViewModels and repositories
- UI tests for critical user flows
- Audio functionality testing
- Database migration testing

## Accessibility Requirements

### Child Accessibility
- Large touch targets (minimum 48dp)
- Clear visual hierarchy
- Simple language in all text
- Consistent interaction patterns

### Technical Accessibility
- Proper content descriptions for all interactive elements
- Support for different screen densities
- Responsive layout for tablets and phones
- Graceful handling of system font size changes

## Security and Privacy

### Child Safety
- No external network requests without parental consent
- Local data storage only
- No personal information collection
- Safe, age-appropriate content only

### Data Protection
- Encrypt sensitive progress data
- Implement proper data backup/restore
- Clear data deletion options
- Minimal permission requests

## Performance Benchmarks

### Loading Times
- App startup: < 3 seconds
- Screen transitions: < 500ms
- Audio playback: < 200ms delay
- Canvas drawing: 60fps minimum

### Memory Usage
- Maximum heap usage: 100MB
- Efficient bitmap management
- Proper audio resource cleanup
- Minimal background processing

## Maintenance Guidelines

### Code Organization
- Consistent package structure
- Proper separation of concerns
- Clear documentation for public APIs
- Regular dependency updates

### Asset Management
- Optimized image assets
- Compressed audio files
- Proper resource naming
- Version control for all assets

These rules ensure the Kids-Learning application maintains high quality, child-friendly design, and optimal performance while providing an engaging educational experience.