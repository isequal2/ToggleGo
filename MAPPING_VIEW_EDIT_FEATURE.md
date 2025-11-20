# Mapping View and Edit Feature - Implementation Summary

**Date:** November 19, 2025

## ✅ Completed Features

### 1. View Mapping Functionality
- **Added View Button**: Each mapping in the table now has a "View" button
- **View Modal**: Clicking "View" opens a modal showing:
  - Bank ID
  - Version number
  - Status (Active/Inactive)
  - Created date
  - Full mapping definition (formatted JSON)
- **Read-only Display**: View mode displays the mapping in a formatted, readable JSON format

### 2. Edit Mapping Functionality
- **Added Edit Button**: Each mapping has an "Edit" button
- **Edit Modal**: Clicking "Edit" opens the same modal in edit mode
- **Versioning**: When a mapping is edited and saved, it automatically:
  - Creates a new version (increments version number)
  - Deactivates all previous versions for that bank
  - Activates the new version by default
- **JSON Validation**: The edit form validates JSON before saving
- **Format JSON Button**: Users can format their JSON for better readability

### 3. Backend Updates
- **New PUT Endpoint**: `/api/v1/mappings/{bankId}`
  - Accepts `mappingDefinition` in request body
  - Creates a new version automatically
  - Deactivates previous versions
  - Returns the new mapping with incremented version
- **Update Service Method**: `MappingService.updateMapping()` handles versioning logic

### 4. Version History Integration
- **View from History**: Users can view mapping details from the version history modal
- **Seamless Navigation**: Clicking "View Details" in version history opens the view modal

### 5. Latest Version Usage
- **Transform Service**: Already configured to use the latest active version by default
- **Automatic Selection**: When `mappingVersion` is null, the service uses:
  ```java
  findFirstByTenantIdAndBankIdAndIsActiveTrueOrderByVersionDesc()
  ```
- **Version Override**: Users can still specify a specific version if needed

## 📁 Files Modified

### Backend Files
- `backend/admin-service/src/main/java/com/togglegopayments/admin/service/MappingService.java`
  - Added `updateMapping()` method with versioning logic
  
- `backend/admin-service/src/main/java/com/togglegopayments/admin/controller/MappingController.java`
  - Added `PUT /api/v1/mappings/{bankId}` endpoint
  - Added `UpdateMappingRequest` record

### Frontend Files
- `frontend/src/components/mappings/MappingViewEditModal.tsx` (NEW)
  - Complete view/edit modal component
  - Handles both view and edit modes
  - JSON validation and formatting
  
- `frontend/src/components/mappings/MappingTable.tsx`
  - Added "View" and "Edit" buttons
  - Added callbacks for view and edit actions
  
- `frontend/src/components/mappings/MappingVersionHistory.tsx`
  - Added `onView` callback prop
  - Updated "View Details" button to use callback
  
- `frontend/src/pages/admin/MappingsList.tsx`
  - Integrated view/edit modal state management
  - Connected table actions to modal
  
- `frontend/src/services/mappingService.ts`
  - Added `updateMapping()` method

## 🎯 User Experience

### Viewing a Mapping
1. Click "View" button on any mapping row
2. Modal opens showing mapping details
3. JSON is formatted and readable
4. Click "Close" to dismiss

### Editing a Mapping
1. Click "Edit" button on any mapping row
2. Modal opens in edit mode with current mapping definition
3. Modify the JSON definition
4. Click "Format JSON" to auto-format
5. Click "Save as New Version" to create new version
6. Previous versions are automatically deactivated
7. New version becomes active

### Versioning Behavior
- **New Version Creation**: Each edit creates a new version number
- **Automatic Deactivation**: All previous versions are deactivated
- **Latest is Active**: New version is active by default
- **Transform Uses Latest**: Conversions automatically use the latest active version

## 🔍 API Endpoints

### View Mapping
```
GET /api/v1/mappings/{bankId}/versions/{version}
```

### Edit Mapping (Creates New Version)
```
PUT /api/v1/mappings/{bankId}
Body: { "mappingDefinition": "..." }
Response: { "id": "...", "bankId": "...", "version": N, "message": "..." }
```

## ✅ Testing Checklist

- [x] View button opens modal with mapping details
- [x] Edit button opens modal in edit mode
- [x] JSON validation works correctly
- [x] Format JSON button works
- [x] Saving creates new version
- [x] Previous versions are deactivated
- [x] New version is active
- [x] Version history can open view modal
- [x] Transform service uses latest version by default
- [x] Backend compiles without errors

## 🚀 Usage Example

1. **View a Mapping**:
   - Navigate to Mappings page
   - Click "View" on any mapping
   - See formatted JSON definition

2. **Edit a Mapping**:
   - Click "Edit" on a mapping
   - Modify the JSON definition
   - Click "Save as New Version"
   - New version is created (e.g., v1 → v2)
   - Previous version is deactivated

3. **Verify Versioning**:
   - Check version history for the bank
   - See all versions listed
   - Only the latest version is active
   - Transformations use the latest active version

## 📝 Notes

- **Version Numbers**: Automatically incremented (1, 2, 3, ...)
- **Active Status**: Only one version per bank can be active at a time
- **JSON Format**: Users can format JSON for readability
- **Validation**: Invalid JSON is rejected before saving
- **Default Behavior**: Transform service always uses the latest active version unless a specific version is requested

