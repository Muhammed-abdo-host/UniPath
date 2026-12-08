<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\PasswordResetCode;
use App\Models\User;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Facades\Mail;
use Illuminate\Support\Facades\Storage;
use Illuminate\Validation\ValidationException;

class AuthController extends Controller
{
    public function register(Request $request): JsonResponse
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:255'],
            'email' => ['required', 'email', 'max:255', 'unique:users,email'],
            'student_id' => ['required', 'string', 'max:255', 'unique:users,student_id'],
            'password' => ['required', 'string', 'min:8', 'confirmed'],
            'department' => ['nullable', 'string', 'max:255'],
            'level' => ['nullable', 'integer', 'between:1,8'],
        ]);
        $user = User::create([...$data, 'role' => 'student']);

        return response()->json([
            'user' => $user,
            'token' => $user->createToken('android')->plainTextToken,
        ], 201);
    }

    public function login(Request $request): JsonResponse
    {
        $data = $request->validate([
            'email' => ['required', 'email'],
            'password' => ['required', 'string'],
        ]);
        $user = User::where('email', $data['email'])->first();
        if (! $user || ! Hash::check($data['password'], $user->password)) {
            throw ValidationException::withMessages(['email' => ['بيانات الدخول غير صحيحة.']]);
        }

        return response()->json([
            'user' => $user,
            'token' => $user->createToken('android')->plainTextToken,
        ]);
    }

    public function me(Request $request): JsonResponse
    {
        return response()->json(['user' => $request->user()]);
    }

    public function forgotPassword(Request $request): JsonResponse
    {
        $data = $request->validate(['email' => ['required', 'email']]);
        $userExists = User::where('email', $data['email'])->exists();
        if ($userExists) {
            $code = (string) random_int(100000, 999999);
            PasswordResetCode::updateOrCreate(
                ['email' => $data['email']],
                ['code' => Hash::make($code), 'expires_at' => now()->addMinutes(10)],
            );
            Mail::raw("رمز استعادة كلمة مرور UniPath هو: {$code}. ينتهي خلال 10 دقائق.", function ($message) use ($data): void {
                $message->to($data['email'])->subject('رمز استعادة كلمة مرور UniPath');
            });
        }

        return response()->json(['message' => 'إذا كان البريد مسجلًا، سيصلك رمز استعادة صالح لعشر دقائق.']);
    }

    public function resetPassword(Request $request): JsonResponse
    {
        $data = $request->validate([
            'email' => ['required', 'email'],
            'code' => ['required', 'digits:6'],
            'password' => ['required', 'string', 'min:8', 'confirmed'],
        ]);
        $reset = PasswordResetCode::where('email', $data['email'])->latest('id')->first();
        if (! $reset || $reset->expires_at->isPast() || ! Hash::check($data['code'], $reset->code)) {
            throw ValidationException::withMessages(['code' => ['رمز الاستعادة غير صحيح أو انتهت صلاحيته.']]);
        }
        $user = User::where('email', $data['email'])->firstOrFail();
        $user->update(['password' => $data['password']]);
        $user->tokens()->delete();
        $reset->delete();

        return response()->json(['message' => 'تم تغيير كلمة المرور. سجّل الدخول بكلمة المرور الجديدة.']);
    }

    public function updateProfile(Request $request): JsonResponse
    {
        $data = $request->validate([
            'name' => ['sometimes', 'required', 'string', 'max:255'],
            'avatar' => ['nullable', 'image', 'mimes:jpg,jpeg,png,webp', 'max:2048'],
        ]);
        $user = $request->user();
        if (isset($data['avatar'])) {
            if ($user->avatar) {
                Storage::disk('public')->delete($user->avatar);
            }
            $data['avatar'] = $data['avatar']->store('avatars', 'public');
        }
        $user->update($data);

        return response()->json(['user' => $user->fresh()]);
    }

    public function updatePassword(Request $request): JsonResponse
    {
        $data = $request->validate([
            'current_password' => ['required', 'string'],
            'password' => ['required', 'string', 'min:8', 'confirmed'],
        ]);
        if (! Hash::check($data['current_password'], $request->user()->password)) {
            throw ValidationException::withMessages(['current_password' => ['كلمة المرور الحالية غير صحيحة.']]);
        }
        $request->user()->update(['password' => $data['password']]);

        return response()->json(['message' => 'تم تحديث كلمة المرور.']);
    }

    public function logout(Request $request): JsonResponse
    {
        $request->user()->currentAccessToken()?->delete();

        return response()->json(['message' => 'تم تسجيل الخروج.']);
    }
}
